package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.lan.PlayerRules;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.ModuleManager;
import java.util.Properties;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.zombie.Husk;

/**
 * Joins a world that someone else hosts, over a real connection. A second game can't run inside the tests, so a
 * dedicated server plays a LAN host who has Bloodlust too. Like a LAN host, it does not own the joining player and
 * allows flying.
 */
public final class GuestTest implements FabricClientGameTest {
	/** The block right in front of the player's eyes when they stand at (0.5, 0.5) and look south. */
	private static final int EYE_LEVEL = -59;

	@Override
	public void runTest(ClientGameTestContext context) {
		checkLimits();
		World.resetModules();
		ModuleManager modules = Bloodlust.modules();
		Properties properties = new Properties();
		properties.setProperty("server-ip", "127.0.0.1");
		properties.setProperty("gamemode", "survival");
		properties.setProperty("allow-flight", "true");

		try (var server = context.worldBuilder().createServer(properties)) {
			try (var connection = server.connect()) {
				connection.getClientWorld().waitForChunksRender();
				teleport(context, server);

				enable(context, modules.reach);
				check(context.computeOnClient(minecraft -> modules.reach.isActive()),
						"A guest's modules run without asking the host");
				check(reach(server) == 7, "The host knows the guest's reach");
				testFly(context, server, modules);
				testMining(context, server, modules);
				testKillAura(context, server, modules);

				enable(context, modules.reach);
				check(reach(server) == 7, "The host knows the guest's reach again");
			}

			context.waitTicks(5);

			try (var connection = server.connect()) {
				connection.getClientWorld().waitForChunksRender();
				context.waitTicks(10);
				check(context.computeOnClient(minecraft -> modules.reach.isActive()) && reach(server) == 7,
						"A guest who joins again tells the host again");
			}
		} finally {
			World.resetModules();
		}
	}

	private static void checkLimits() {
		PlayerRules limited = new PlayerRules(5000, 5000, Double.NaN, true).limited();
		check(limited.equals(new PlayerRules(10, 12, 0, true)), "The host limits what a guest can ask for");
	}

	private static void testFly(ClientGameTestContext context, TestDedicatedServerContext server, ModuleManager modules) {
		// Otherwise Fly itself would block the fall damage that No Fall is tested with.
		context.runOnClient(minecraft -> modules.fly.safeLanding.set(false));
		enable(context, modules.fly);
		context.getInput().holdKeyFor(options -> options.keyJump, 40);
		context.waitTicks(100);
		checkBetween(ask(server, ServerPlayer::getY) - GROUND, 8, 25, "Height of a guest who hovers for 5 seconds");
		disable(context, modules.fly);
		enable(context, modules.noFall);
		context.waitTicks(80);
		checkBetween(ask(server, ServerPlayer::getY) - GROUND, 0, 0.01, "Height of the guest after falling");
		checkBetween(ask(server, ServerPlayer::getHealth), 20, 20, "Health of the guest after falling with No Fall");
		disable(context, modules.noFall);
		teleport(context, server);
	}

	private static void testMining(ClientGameTestContext context, TestDedicatedServerContext server,
			ModuleManager modules) {
		server.runCommand("setblock 0 " + EYE_LEVEL + " 2 minecraft:stone");
		context.runOnClient(minecraft -> modules.fastBreak.multiplier.set(10.0));
		enable(context, modules.fastBreak);
		context.getInput().holdKeyFor(options -> options.keyAttack, 25);
		context.waitTicks(5);
		check(ask(server, player -> player.level().getBlockState(new BlockPos(0, EYE_LEVEL, 2)).isAir()),
				"The host accepts a guest's Fast Break");
		disable(context, modules.fastBreak);
		disable(context, modules.reach);
		check(reach(server) == 4.5, "The host forgets the guest's reach after switching it off");
	}

	private static void testKillAura(ClientGameTestContext context, TestDedicatedServerContext server,
			ModuleManager modules) {
		server.runCommand("summon husk 0.5 -60 3 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
		server.runCommand("item replace entity @a hotbar.0 with minecraft:diamond_sword");
		enable(context, modules.killAura);
		context.waitTicks(100);
		check(ask(server, player -> {
			for (var entity : player.level().getAllEntities()) {
				if (entity instanceof Husk husk && husk.isAlive()) {
					return false;
				}
			}

			return true;
		}), "A guest's Kill Aura kills a husk");
		disable(context, modules.killAura);
	}

	/** The guest's block reach as the host sees it. */
	private static double reach(TestDedicatedServerContext server) {
		return ask(server, ServerPlayer::blockInteractionRange);
	}

	private static <T> T ask(TestDedicatedServerContext server, Function<ServerPlayer, T> question) {
		return server.computeOnServer(running -> question.apply(running.getPlayerList().getPlayers().getFirst()));
	}

	private static void teleport(ClientGameTestContext context, TestDedicatedServerContext server) {
		server.runCommand("tp @a 0.5 " + GROUND + " 0.5 0 0");
		context.waitTicks(10);
	}

	private static void enable(ClientGameTestContext context, Module module) {
		context.runOnClient(minecraft -> module.setEnabled(true));
		context.waitTicks(5);
	}

	private static void disable(ClientGameTestContext context, Module module) {
		context.runOnClient(minecraft -> module.setEnabled(false));
		context.waitTicks(5);
	}
}
