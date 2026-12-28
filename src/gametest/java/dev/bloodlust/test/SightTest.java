package dev.bloodlust.test;

import static dev.bloodlust.test.Pixels.brightness;
import static dev.bloodlust.test.Pixels.count;
import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import dev.bloodlust.Bloodlust;
import java.awt.image.BufferedImage;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.phys.HitResult;

/** The modules that show more, or less, than the game does. */
public final class SightTest implements FabricClientGameTest {
	/** The colours of raw gold and of names of hostile mobs. Textures and small letters vary, so neither is exact. */
	private static final int GOLD = 0xDDA62F;
	private static final int HOSTILE = 0xFF6B81;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			testXRay(context, world);
			testNameTags(context, world);
			testLightLevels(context, world);
			testTrajectories(context, world);
			testWaypoints(context, world);
			testClearView(context, world);
			testToasts(context, world);
		}
	}

	private static void testXRay(ClientGameTestContext context, World world) {
		world.command("fill -12 -60 5 12 -50 5 minecraft:stone");
		world.command("fill -2 -60 9 2 -57 9 minecraft:raw_gold_block");
		context.waitTicks(40);
		int before = gold(world, "xray-off");
		world.enable(world.modules.xray);
		context.waitTicks(60);
		int during = gold(world, "xray-on");
		check(before < 50 && during > 2000, "Gold pixels behind a wall: " + before + " normally, " + during + " with X-Ray");
		world.walk(40);
		check(world.position().z < 5, "The wall is still solid with X-Ray on");
		world.disable(world.modules.xray);
		context.waitTicks(60);
		world.teleport(0.5, GROUND, 0.5);
		check(gold(world, "xray-off-again") < 50, "Everything is back after switching X-Ray off");
		world.command("fill -2 -60 9 2 -57 9 minecraft:air");
	}

	/** Looks only at the middle of the screen, because the player's sleeve is golden too. */
	private static int gold(World world, String name) {
		BufferedImage image = world.screenshot(name);
		return count(image.getSubimage(image.getWidth() / 4, image.getHeight() / 4, image.getWidth() / 2,
				image.getHeight() / 2), GOLD, 120);
	}

	private static void testNameTags(ClientGameTestContext context, World world) {
		world.command("summon husk 1.5 -60 8.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Health:8f}");
		world.command("summon cow -2.5 -60 8.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
		context.waitTicks(10);
		check(count(world.screenshot("name-tags-off"), HOSTILE, 60) == 0, "No label shows through the wall at first");
		world.enable(world.modules.nameTags);
		world.settle();
		check(count(world.screenshot("name-tags"), HOSTILE, 60) > 10, "Name Tags labels the husk behind the wall");
		world.disable(world.modules.nameTags);
		world.command("kill @e[type=!player]");
		world.command("fill -12 -60 5 12 -50 5 minecraft:air");
	}

	private static void testLightLevels(ClientGameTestContext context, World world) {
		world.command("fill 4 -60 4 8 -56 8 minecraft:stone hollow");
		world.enable(world.modules.lightLevels);
		context.waitTicks(30);
		check(dangerous(context, world) == 9, "Light Levels marks the 9 blocks of floor in a dark room");
		world.command("setblock 6 -59 6 minecraft:torch");
		context.waitTicks(30);
		check(dangerous(context, world) == 0, "Light Levels marks none of them next to a torch");
		world.command("tp @a 0.5 -60 0.5 0 30");
		context.waitTicks(5);
		context.takeScreenshot("light-levels");
		world.disable(world.modules.lightLevels);
		world.command("fill 4 -60 4 8 -56 8 minecraft:air");
	}

	private static long dangerous(ClientGameTestContext context, World world) {
		return context.computeOnClient(minecraft -> (long) world.modules.lightLevels.dangerousSpots());
	}

	private static void testTrajectories(ClientGameTestContext context, World world) {
		world.give("hotbar.0", "minecraft:ender_pearl 4");
		world.selectSlot(0);
		world.command("tp @a 0.5 -60 0.5 0 -10");
		context.waitTicks(10);
		world.enable(world.modules.trajectories);
		world.enable(world.modules.noFall);
		context.waitTicks(2);
		context.takeScreenshot("trajectories");
		HitResult predicted = context.computeOnClient(minecraft -> world.modules.trajectories.predict(minecraft.player));
		check(predicted != null && predicted.getType() == HitResult.Type.BLOCK, "Trajectories sees where a pearl lands");
		check(predicted.getLocation().z > 15, "The pearl is expected to fly a good distance");
		world.input.pressKey(options -> options.keyUse);
		context.waitTicks(60);
		// The game adds a little randomness to every throw.
		checkBetween(world.position().distanceTo(predicted.getLocation()), 0, 2,
				"Distance between where the pearl landed and where it was expected");
		world.disable(world.modules.noFall);
		world.disable(world.modules.trajectories);
		world.command("clear @a");
	}

	private static void testWaypoints(ClientGameTestContext context, World world) {
		world.teleport(3.5, GROUND, 30.5);
		context.runOnClient(minecraft -> world.modules.waypoints.addHere(minecraft.player, "Village"));
		world.teleport(0.5, GROUND, 0.5);
		context.waitTicks(5);
		context.takeScreenshot("waypoint");
		check(context.computeOnClient(minecraft -> world.modules.waypoints.shown(minecraft.player).size()) == 1,
				"A waypoint in range is shown");
		world.command("gamemode spectator @a");
		world.command("execute in minecraft:the_nether run tp @a 0.5 100 0.5");
		context.waitTicks(40);
		check(context.computeOnClient(minecraft -> world.modules.waypoints.shown(minecraft.player).isEmpty()),
				"It stays hidden in another dimension");
		world.command("execute in minecraft:overworld run tp @a 0.5 -60 0.5 0 0");
		world.command("gamemode survival @a");
		context.waitTicks(40);
		check(context.computeOnClient(minecraft -> world.modules.waypoints.shown(minecraft.player).size()) == 1,
				"It is back after coming home");
		context.runOnClient(minecraft -> Bloodlust.waypoints().remove(Bloodlust.waypoints().here().getFirst()));
		world.disable(world.modules.waypoints);
	}

	private static void testClearView(ClientGameTestContext context, World world) {
		world.command("weather rain");
		world.give("armor.head", "minecraft:carved_pumpkin");
		world.command("effect give @a minecraft:fire_resistance 60");
		world.command("effect give @a minecraft:blindness 60");
		world.teleport(0.5, GROUND, 0.5);
		world.command("setblock 0 -60 0 minecraft:fire");
		context.waitTicks(100);
		double covered = brightness(world.screenshot("clear-view-off"));
		world.enable(world.modules.clearView);
		// Splashes that are already there take a moment to disappear.
		context.waitTicks(50);
		double clear = brightness(world.screenshot("clear-view-on"));
		check(clear > covered * 1.5, "Clear View brightens a covered screen: " + covered + " to " + clear);
		world.disable(world.modules.clearView);
		world.command("weather clear");
		world.command("effect clear @a");
		world.command("setblock 0 -60 0 minecraft:air");
		world.command("clear @a");
	}

	private static void testToasts(ClientGameTestContext context, World world) {
		context.runOnClient(minecraft -> {
			Bloodlust.toasts().toggled(world.modules.speed);
			Bloodlust.toasts().toggled(world.modules.fly);
			Bloodlust.toasts().warn("Diamond Pickaxe", "61 uses left");
		});
		world.settle();
		context.takeScreenshot("toasts");
	}
}
