package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.waypoint.Waypoint;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** The modules that keep going while you are not at the keyboard. */
public final class AwayTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			testAntiAfk(context, world);
			testAutoFish(context, world);
			testAutoRespawn(context, world);
		}
	}

	private static void testAntiAfk(ClientGameTestContext context, World world) {
		checkBetween(world.highest(120), 0, 0.01, "Height reached while standing still for 6 seconds");
		context.runOnClient(minecraft -> world.modules.antiAfk.interval.set(5.0));
		world.enable(world.modules.antiAfk);
		checkBetween(world.highest(90), 0, 0.01, "Height reached before Anti AFK does something");
		checkBetween(world.highest(30), 1.2, 1.3, "Height reached when Anti AFK jumps");
		world.disable(world.modules.antiAfk);
	}

	private static void testAutoFish(ClientGameTestContext context, World world) {
		world.command("fill -4 -63 4 4 -61 14 minecraft:water");
		world.give("hotbar.0", "minecraft:fishing_rod[enchantments={lure:3}]");
		world.selectSlot(0);
		world.command("tp @a 0.5 -60 2.5 0 10");
		context.waitTicks(10);
		world.enable(world.modules.autoFish);
		world.input.pressKey(options -> options.keyUse);
		context.waitTicks(10);
		check(isFishing(context), "The line is in the water");
		int waited = 0;

		while (filledSlots(world) == 1 && waited++ < 150) {
			context.waitTicks(10);
		}

		check(filledSlots(world) > 1, "Auto Fish catches something");
		context.waitTicks(40);
		check(isFishing(context), "Auto Fish casts again");
		context.takeScreenshot("auto-fish");
		world.disable(world.modules.autoFish);
		world.command("clear @a");
	}

	private static boolean isFishing(ClientGameTestContext context) {
		return context.computeOnClient(minecraft -> minecraft.player.fishing != null);
	}

	private static int filledSlots(World world) {
		return world.onServer(player -> (int) player.getInventory().getNonEquipmentItems().stream()
				.filter(stack -> !stack.isEmpty()).count());
	}

	private static void testAutoRespawn(ClientGameTestContext context, World world) {
		world.teleport(20.5, GROUND, 0.5);
		world.enable(world.modules.autoRespawn);
		world.enable(world.modules.waypoints);
		world.command("kill @p");
		context.waitTicks(80);
		check(context.computeOnClient(minecraft -> minecraft.player.isAlive() && minecraft.screen == null),
				"Auto Respawn skips the death screen");
		List<Waypoint> saved = context.computeOnClient(minecraft -> List.copyOf(Bloodlust.waypoints().here()));
		check(saved.size() == 1 && saved.getFirst().death() && saved.getFirst().pos().getX() == 20,
				"Waypoints remembers where you died");
		context.runOnClient(minecraft -> Bloodlust.waypoints().remove(saved.getFirst()));
		world.disable(world.modules.waypoints);
		world.disable(world.modules.autoRespawn);
	}
}
