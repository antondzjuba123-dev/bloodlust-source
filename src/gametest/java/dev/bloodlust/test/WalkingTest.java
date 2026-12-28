package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.level.block.Blocks;

/** The modules that press keys for you or change how you get around. */
public final class WalkingTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			testAutoWalk(context, world);
			testInventoryMove(context, world);
			testHighJump(context, world);
			testSpider(context, world);
			testNoSlow(context, world);
			testScaffold(context, world);
		}
	}

	private static void testAutoWalk(ClientGameTestContext context, World world) {
		world.command("fill -2 -60 6 2 -60 6 minecraft:stone");
		world.teleport(0.5, GROUND, 0.5);
		world.enable(world.modules.autoWalk);
		context.waitTicks(70);
		check(world.position().z > 9, "Auto Walk walks by itself and jumps over a block");

		world.enable(world.modules.freecam);
		context.waitTicks(10);
		double before = world.position().z;
		context.waitTicks(20);
		checkBetween(world.position().z - before, 0, 0.01, "Distance walked while Freecam is on");
		world.disable(world.modules.freecam);
		world.disable(world.modules.autoWalk);
		world.command("fill -2 -60 6 2 -60 6 minecraft:air");
	}

	private static void testInventoryMove(ClientGameTestContext context, World world) {
		world.teleport(0.5, GROUND, 0.5);
		context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
		world.input.holdKeyFor(InputConstants.KEY_W, 20);
		checkBetween(world.position().z, 0.49, 0.51, "Position after pressing W in the inventory without Inventory Move");
		world.enable(world.modules.inventoryMove);
		world.input.holdKeyFor(InputConstants.KEY_W, 20);
		check(world.position().z > 2.5, "Inventory Move walks with the inventory open");

		context.setScreen(() -> new ChatScreen("", false));
		world.teleport(0.5, GROUND, 0.5);
		world.input.holdKeyFor(InputConstants.KEY_W, 20);
		checkBetween(world.position().z, 0.49, 0.51, "Position after typing W in the chat");
		context.setScreen(() -> null);
		world.disable(world.modules.inventoryMove);
	}

	private static void testHighJump(ClientGameTestContext context, World world) {
		world.teleport(0.5, GROUND, 0.5);
		world.input.holdKeyFor(options -> options.keyJump, 2);
		checkBetween(world.highest(30), 1.2, 1.3, "Height of a normal jump");
		world.enable(world.modules.highJump);
		world.input.holdKeyFor(options -> options.keyJump, 2);
		checkBetween(world.highest(40), 2.99, 3.05, "Height of a 3 block High Jump");
		context.runOnClient(minecraft -> world.modules.highJump.height.set(10.0));
		world.enable(world.modules.noFall);
		world.input.holdKeyFor(options -> options.keyJump, 2);
		checkBetween(world.highest(70), 9.99, 10.05, "Height of a 10 block High Jump");
		world.disable(world.modules.noFall);
		world.disable(world.modules.highJump);
	}

	private static void testSpider(ClientGameTestContext context, World world) {
		world.command("fill -2 -60 4 2 -53 12 minecraft:stone");
		world.teleport(0.5, GROUND, 2.5);
		world.walk(30);
		checkBetween(world.position().y - GROUND, 0, 0.01, "Height at a wall without Spider");
		world.enable(world.modules.spider);
		world.walk(80);
		checkBetween(world.position().y - GROUND, 8, 8.01, "Height after climbing the wall with Spider");
		world.disable(world.modules.spider);
		world.command("fill -2 -60 4 2 -53 12 minecraft:air");
	}

	private static void testNoSlow(ClientGameTestContext context, World world) {
		world.give("hotbar.0", "minecraft:shield");
		world.selectSlot(0);
		world.teleport(0.5, GROUND, 0.5);
		double normal = world.walk(40);
		check(blockAndWalk(context, world) < normal * 0.5, "Blocking with a shield slows you down");
		world.enable(world.modules.noSlow);
		checkBetween(blockAndWalk(context, world) / normal, 0.97, 1.03, "Speed while blocking with No Slow");
		world.disable(world.modules.noSlow);

		world.command("fill -1 -60 2 1 -59 20 minecraft:cobweb");
		world.teleport(0.5, GROUND, 0.5);
		check(world.walk(40) < normal * 0.5, "Cobwebs hold you");
		world.enable(world.modules.noSlow);
		world.teleport(0.5, GROUND, 0.5);
		checkBetween(world.walk(40) / normal, 0.97, 1.03, "Speed through cobwebs with No Slow");
		world.command("fill -1 -60 2 1 -59 20 minecraft:air");
		world.disable(world.modules.noSlow);
	}

	private static double blockAndWalk(ClientGameTestContext context, World world) {
		world.teleport(0.5, GROUND, 0.5);
		world.input.holdKey(options -> options.keyUse);
		context.waitTicks(3);
		double distance = world.walk(40);
		world.input.releaseKey(options -> options.keyUse);
		context.waitTicks(3);
		return distance;
	}

	private static void testScaffold(ClientGameTestContext context, World world) {
		world.command("clear @a");
		world.command("fill -1 -50 -1 1 -50 1 minecraft:stone");
		world.give("hotbar.0", "minecraft:diamond_sword");
		world.give("hotbar.1", "minecraft:sand 64");
		world.give("hotbar.2", "minecraft:oak_planks 64");
		world.selectSlot(0);
		world.teleport(0.5, -49, 0.5);
		world.enable(world.modules.scaffold);
		world.walk(60);
		checkBetween(world.position().y, -49, -48.99, "Height after walking over nothing with Scaffold");
		check(world.position().z > 10, "Scaffold lets you walk on over nothing");
		check(world.block(0, -50, 8).is(Blocks.OAK_PLANKS), "Scaffold builds its bridge on the server, and not from sand");
		check(world.selectedSlot() == 0, "Scaffold leaves the sword in your hand");
		context.takeScreenshot("scaffold");

		world.input.holdKeyFor(options -> options.keyJump, 80);
		context.waitTicks(20);
		check(world.position().y > -45, "Scaffold builds a tower while you jump");
		world.disable(world.modules.scaffold);
	}
}
