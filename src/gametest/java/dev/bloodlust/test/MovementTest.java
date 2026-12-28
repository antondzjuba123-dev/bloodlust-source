package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.module.movement.FlyModule;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.phys.Vec3;

public final class MovementTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			testSpeed(context, world);
			testFly(context, world);
			testLanding(context, world);
			testNoFall(context, world);
			testAutoSprint(context, world);
			testStep(context, world);
			testSafeWalk(context, world);
		}
	}

	private static void testNoFall(ClientGameTestContext context, World world) {
		world.command("effect give @a minecraft:instant_health 1 10");
		context.waitTicks(10);
		world.enable(world.modules.noFall);
		float before = world.health();
		world.teleport(0.5, GROUND + 30, 0.5);
		context.waitTicks(80);
		checkBetween(world.position().y - GROUND, 0, 0.01, "Height after falling with No Fall");
		checkBetween(world.health(), before, 20, "Health after falling 30 blocks with No Fall");
		world.disable(world.modules.noFall);
	}

	private static void testAutoSprint(ClientGameTestContext context, World world) {
		world.command("effect give @a minecraft:saturation 1 20");
		world.teleport(0.5, GROUND, 0.5);
		double normal = walk(world, 60);
		world.enable(world.modules.autoSprint);
		world.teleport(0.5, GROUND, 0.5);
		checkBetween(walk(world, 60) / normal, 1.2, 1.4, "Distance with Auto Sprint compared to walking");
		world.disable(world.modules.autoSprint);
	}

	private static void testStep(ClientGameTestContext context, World world) {
		world.command("fill -2 -60 5 2 -60 12 minecraft:stone");
		world.command("fill -2 -59 9 2 -58 12 minecraft:stone");
		world.teleport(0.5, GROUND, 2.5);
		walk(world, 40);
		check(world.position().z < 5, "Without Step a block stops the player");

		world.enable(world.modules.step);
		world.teleport(0.5, GROUND, 2.5);
		walk(world, 50);
		checkBetween(world.position().y - GROUND, 1, 1.01, "Height after stepping up one block");
		check(world.position().z < 9, "A two block wall still stops the player");
		context.runOnClient(minecraft -> world.modules.step.height.set(2.0));
		walk(world, 20);
		checkBetween(world.position().y - GROUND, 3, 3.01, "Height after stepping up two blocks");
		context.waitTicks(5);
		double gap = world.onServer(player -> player.position()).distanceTo(world.position());
		checkBetween(gap, 0, 0.05, "Distance between the player here and on the server");
		world.disable(world.modules.step);
	}

	private static void testSafeWalk(ClientGameTestContext context, World world) {
		world.command("fill -1 -50 -1 1 -50 3 minecraft:stone");
		world.enable(world.modules.safeWalk);
		world.teleport(0.5, -49, 0.5);
		walk(world, 60);
		checkBetween(world.position().y, -49, -48.99, "Height after walking at an edge with Safe Walk");
		checkBetween(world.position().z, 4, 4.31, "Safe Walk stops right at the edge");

		// One block high, with Step on as well.
		world.enable(world.modules.step);
		world.command("fill -1 -60 -20 1 -60 -16 minecraft:stone");
		world.teleport(0.5, -59, -18.5);
		walk(world, 60);
		checkBetween(world.position().y, -59, -58.99, "Height at a one block edge with Safe Walk and Step");
		world.disable(world.modules.step);
		world.disable(world.modules.safeWalk);
		walk(world, 30);
		checkBetween(world.position().y, GROUND, GROUND + 0.01, "Height after walking on without Safe Walk");
	}

	private static void testSpeed(ClientGameTestContext context, World world) {
		double normal = walk(world, 60);
		context.runOnClient(minecraft -> {
			world.modules.speed.setEnabled(true);
			world.modules.speed.multiplier.set(2.0);
		});
		world.teleport(0.5, GROUND, 0.5);
		double fast = walk(world, 60);
		checkBetween(fast / normal, 1.8, 2.05, "Distance walked at 2x compared to normal");

		context.runOnClient(minecraft -> world.modules.speed.setEnabled(false));
		world.teleport(0.5, GROUND, 0.5);
		context.waitTicks(30);
		checkBetween(walk(world, 60) / normal, 0.99, 1.01, "Distance walked after switching off compared to normal");
	}

	private static double walk(World world, int ticks) {
		double start = world.position().z;
		world.input.holdKeyFor(options -> options.keyUp, ticks);
		return world.position().z - start;
	}

	private static void testFly(ClientGameTestContext context, World world) {
		FlyModule fly = world.modules.fly;
		world.teleport(0.5, GROUND, 0.5);
		world.input.pressKey(InputConstants.KEY_V);
		context.waitTicks(5);
		check(context.computeOnClient(minecraft -> fly.isActive()), "The V key switches Fly on");

		world.input.holdKeyFor(options -> options.keyJump, 60);
		context.waitTicks(30);
		double height = world.position().y;
		checkBetween(height - GROUND, 22, 30, "Height after climbing for 3 seconds at 9 blocks/s");
		context.waitTicks(40);
		checkBetween(Math.abs(world.position().y - height), 0, 0.01, "Height lost while hovering for 2 seconds");

		world.input.holdKey(options -> options.keyUp);
		context.waitTicks(40);
		Vec3 from = world.position();
		context.waitTicks(20);
		checkBetween(world.position().distanceTo(from), 11.5, 12.5, "Blocks flown in one second at 12 blocks/s");
		context.takeScreenshot("flying");
		world.input.releaseKey(options -> options.keyUp);
		context.waitTicks(30);

		world.input.holdKeyFor(options -> options.keyShift, 100);
		context.waitTicks(20);
		checkBetween(world.position().y - GROUND, 0, 0.01, "Height after flying down to the ground");
		checkBetween(world.health(), 20, 20, "Health after landing while flying");
	}

	private static void testLanding(ClientGameTestContext context, World world) {
		FlyModule fly = world.modules.fly;
		world.teleport(0.5, GROUND + 30, 0.5);
		context.runOnClient(minecraft -> fly.setEnabled(false));
		context.waitTicks(80);
		checkBetween(world.position().y - GROUND, 0, 0.01, "Height after switching Fly off in the air");
		checkBetween(world.health(), 20, 20, "Health after falling 30 blocks with safe landing");

		// Without Fly, falling has to hurt again.
		context.waitTicks(20);
		world.teleport(0.5, GROUND + 12, 0.5);
		context.waitTicks(60);
		// The fall costs 9 points. Natural healing gives a few back before this is measured.
		checkBetween(world.health(), 8, 16, "Health after a normal 12 block fall");
	}
}
