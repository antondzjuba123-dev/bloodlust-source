package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.util.HttpUtil;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Opens a world to LAN and makes sure that everything still works for the player who hosts it. */
public final class LanTest implements FabricClientGameTest {
	/** The block right in front of the player's eyes when they stand at (0.5, 0.5) and look south. */
	private static final int EYE_LEVEL = -59;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			boolean opened = context.computeOnClient(minecraft -> minecraft.getSingleplayerServer()
					.publishServer(GameType.SURVIVAL, false, HttpUtil.getAvailablePort()));
			check(opened && context.computeOnClient(minecraft -> minecraft.getSingleplayerServer().isPublished()),
					"The world is open to LAN");
			context.waitTicks(20);

			context.runOnClient(minecraft -> world.modules.all().forEach(module -> module.setEnabled(true)));
			context.waitTicks(5);
			List<String> idle = context.computeOnClient(minecraft -> World.idleModules(world.modules));
			check(idle.isEmpty(), "Every module is active in your own LAN world, but not " + idle);
			// Server Switcher opens the server list when it is switched on, and that would eat every key press after this.
			context.runOnClient(minecraft -> minecraft.setScreen(null));
			World.resetModules();
			context.waitTicks(20);
			world.teleport(0.5, GROUND, 0.5);

			testFly(context, world);
			testServerAgrees(context, world);
			testKillAura(context, world);
		}
	}

	private static void testFly(ClientGameTestContext context, World world) {
		// Otherwise Fly itself would block the fall damage that No Fall is tested with.
		context.runOnClient(minecraft -> world.modules.fly.safeLanding.set(false));
		world.enable(world.modules.fly);
		world.input.holdKeyFor(options -> options.keyJump, 40);
		checkBetween(world.position().y - GROUND, 8, 25, "Height after climbing for 2 seconds in a LAN world");
		world.disable(world.modules.fly);
		world.enable(world.modules.noFall);
		context.waitTicks(80);
		checkBetween(world.health(), 20, 20, "Health after falling with No Fall in a LAN world");
		world.disable(world.modules.noFall);
		world.teleport(0.5, GROUND, 0.5);
	}

	private static void testServerAgrees(ClientGameTestContext context, World world) {
		world.command("setblock 0 " + EYE_LEVEL + " 2 minecraft:stone");
		context.runOnClient(minecraft -> world.modules.fastBreak.multiplier.set(10.0));
		world.enable(world.modules.fastBreak);
		world.enable(world.modules.reach);
		check(world.onServer(player -> player.blockInteractionRange() == 7), "The server knows your reach in a LAN world");
		world.input.holdKeyFor(options -> options.keyAttack, 25);
		context.waitTicks(5);
		check(!world.block(0, EYE_LEVEL, 2).is(Blocks.STONE), "The server accepts Fast Break in a LAN world");
		world.disable(world.modules.fastBreak);
		world.disable(world.modules.reach);
	}

	private static void testKillAura(ClientGameTestContext context, World world) {
		world.command("summon husk 0.5 -60 3 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"lan\"]}");
		world.give("hotbar.0", "minecraft:diamond_sword");
		world.selectSlot(0);
		world.enable(world.modules.killAura);
		context.waitTicks(100);
		check(world.count("lan") == 0, "Kill Aura kills a husk in a LAN world");
		world.disable(world.modules.killAura);
	}
}
