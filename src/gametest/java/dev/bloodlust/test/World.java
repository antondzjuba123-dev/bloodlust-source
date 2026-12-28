package dev.bloodlust.test;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.ModuleManager;
import dev.bloodlust.setting.Setting;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A flat survival world with helpers shared by the tests. The ground is at y = -60. */
final class World implements AutoCloseable {
	static final double GROUND = -60;

	final ClientGameTestContext context;
	final TestInput input;
	final ModuleManager modules = Bloodlust.modules();
	private final TestSingleplayerContext world;

	World(ClientGameTestContext context) {
		this.context = context;
		this.input = context.getInput();
		resetModules();
		world = context.worldBuilder().create();
		world.getClientWorld().waitForChunksRender();
		command("gamemode survival @a");
		command("difficulty normal");
		command("time set noon");
		teleport(0.5, GROUND, 0.5);
	}

	/** Modules that do one thing and then switch themselves off again, so they are never active for long. */
	private static final Set<String> ONE_SHOT = Set.of("auto_build", "server_switcher", "fast_chat", "elytra_swap");

	/** The names of the modules that are switched on but not running, leaving out the one-shot ones. Call on the client thread. */
	static List<String> idleModules(ModuleManager modules) {
		return modules.all().stream().filter(module -> !module.isActive() && !ONE_SHOT.contains(module.id()))
				.map(Module::name).toList();
	}

	static void resetModules() {
		for (Module module : Bloodlust.modules().all()) {
			module.setEnabled(false);
			module.settings().forEach(Setting::reset);
		}

		Bloodlust.appearance().all().forEach(Setting::reset);
	}

	/** Runs a command, and fails the test when the game does not understand it. */
	void command(String command) {
		String problem = world.getServer().computeOnServer(server -> {
			var parsed = server.getCommands().getDispatcher().parse(command, server.createCommandSourceStack());
			var exception = Commands.getParseException(parsed);
			return exception == null ? null : exception.getMessage();
		});

		if (problem != null) {
			throw new AssertionError("Command not understood: " + command + " (" + problem + ")");
		}

		world.getServer().runCommand(command);
		context.waitTick();
	}

	/** Puts the player somewhere facing south (positive z) and waits for things to settle. */
	void teleport(double x, double y, double z) {
		command("tp @a " + x + " " + y + " " + z + " 0 0");
		context.waitTicks(5);
	}

	Vec3 position() {
		return context.computeOnClient(minecraft -> minecraft.player.position());
	}

	/** The highest the player gets during this many ticks, measured from the ground. */
	double highest(int ticks) {
		double highest = 0;

		for (int i = 0; i < ticks; i++) {
			highest = Math.max(highest, position().y - GROUND);
			context.waitTick();
		}

		return highest;
	}

	/** Walks forward and returns how far that went. */
	double walk(int ticks) {
		double start = position().z;
		input.holdKeyFor(options -> options.keyUp, ticks);
		return position().z - start;
	}

	/** How many of an item the server thinks the player has. */
	int count(Item item) {
		return onServer(player -> player.getInventory().countItem(item));
	}

	/** Animations run on real time, and the test clock does not wait for it. */
	void settle() {
		for (int i = 0; i < 12; i++) {
			context.waitTicks(1);

			try {
				Thread.sleep(40);
			} catch (InterruptedException e) {
				throw new IllegalStateException(e);
			}
		}
	}

	/** Takes a screenshot and opens it, to look for colours in it. */
	BufferedImage screenshot(String name) {
		try {
			return ImageIO.read(context.takeScreenshot(name).toFile());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** Health as the server sees it. */
	float health() {
		return onServer(ServerPlayer::getHealth);
	}

	/** Asks the server's copy of the player, which is the one that counts. */
	<T> T onServer(Function<ServerPlayer, T> question) {
		return world.getServer().computeOnServer(
				server -> question.apply(server.getPlayerList().getPlayers().getFirst()));
	}

	BlockState block(int x, int y, int z) {
		return onServer(player -> player.level().getBlockState(new BlockPos(x, y, z)));
	}

	/** Puts an item in a slot, named the way the /item command names them. */
	void give(String slot, String item) {
		command("item replace entity @a " + slot + " with " + item);
	}

	int selectedSlot() {
		return context.computeOnClient(minecraft -> minecraft.player.getInventory().getSelectedSlot());
	}

	void selectSlot(int slot) {
		context.runOnClient(minecraft -> minecraft.player.getInventory().setSelectedSlot(slot));
		context.waitTicks(2);
	}

	void enable(Module module) {
		context.runOnClient(minecraft -> module.setEnabled(true));
		context.waitTicks(2);
	}

	void disable(Module module) {
		context.runOnClient(minecraft -> module.setEnabled(false));
		context.waitTicks(2);
	}

	int count(String tag) {
		return world.getServer().computeOnServer(server -> {
			int found = 0;

			for (var entity : server.overworld().getAllEntities()) {
				if (entity.isAlive() && entity.getTags().contains(tag)) {
					found++;
				}
			}

			return found;
		});
	}

	static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}

		Bloodlust.LOGGER.info("[check passed] {}", message);
	}

	static void checkBetween(double value, double min, double max, String what) {
		check(value >= min && value <= max, "%s is %.2f (expected %.2f to %.2f)".formatted(what, value, min, max));
	}

	@Override
	public void close() {
		resetModules();
		world.close();
	}
}
