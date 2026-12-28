package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

public final class WaterTest implements FabricClientGameTest {
	/** Water fills the block below ground level up to 8/9. */
	private static final double SURFACE = GROUND - 1 + 8 / 9.0;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			world.command("fill -6 -63 4 6 -61 40 minecraft:water");
			context.waitTicks(10);

			world.teleport(0.5, GROUND, 10.5);
			context.waitTicks(40);
			check(world.position().y < SURFACE - 0.5, "Without Jesus the player sinks");

			context.runOnClient(minecraft -> world.modules.jesus.setEnabled(true));
			context.waitTicks(60);
			checkBetween(world.position().y, SURFACE - 0.01, SURFACE + 0.01, "Height after rising to the surface");

			world.teleport(0.5, GROUND, 1.5);
			world.input.holdKeyFor(options -> options.keyUp, 90);
			context.takeScreenshot("walking-on-water");
			check(world.position().z > 18, "The player walked from land out onto the water");
			checkBetween(world.position().y, SURFACE - 0.01, SURFACE + 0.01, "Height while walking on water");
			check(context.computeOnClient(minecraft -> minecraft.player.onGround() && !minecraft.player.isInWater()),
					"The player stands on the water and is not swimming");

			world.input.holdKeyFor(options -> options.keyShift, 40);
			check(world.position().y < SURFACE - 0.5, "Sneaking sinks into the water");
			context.waitTicks(60);
			checkBetween(world.position().y, SURFACE - 0.01, SURFACE + 0.01, "Height after letting go of sneak");

			world.teleport(0.5, GROUND + 25, 20.5);
			context.waitTicks(120);
			checkBetween(world.health(), 20, 20, "Health after falling 25 blocks into water");
			checkBetween(world.position().y, SURFACE - 0.01, SURFACE + 0.01, "Height after the splash");

			world.input.holdKeyFor(options -> options.keyJump, 5);
			context.waitTicks(20);
			checkBetween(world.position().y, SURFACE - 0.01, SURFACE + 0.01, "Height after jumping on water");

			// Climb back onto land, which is slightly higher than the water.
			world.teleport(0.5, GROUND, 38.5);
			world.input.holdKeyFor(options -> options.keyUp, 60);
			check(world.position().z > 42 && Math.abs(world.position().y - GROUND) < 0.01,
					"The player walks from water back onto land");
		}
	}
}
