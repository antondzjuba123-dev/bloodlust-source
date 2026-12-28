package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;

import dev.bloodlust.module.combat.TargetKind;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public final class CombatTest implements FabricClientGameTest {
	// Husks, because zombies burn in daylight and would lose health without being hit.
	private static final String STILL = "NoAI:1b,Silent:1b,PersistenceRequired:1b";

	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			world.command("item replace entity @a weapon.mainhand with minecraft:iron_sword");
			summon(world, "husk", 0.5, 3.5, "near", "");
			summon(world, "husk", 0.5, 12.5, "far", "");
			summon(world, "cow", 2.5, 2.5, "cow", "");
			summon(world, "husk", -1.5, 2.5, "named", ",CustomName:'Bob'");
			summon(world, "iron_golem", -2.5, 0.5, "golem", "");
			context.waitTicks(20);

			check(world.count("near") == 1, "Husk survives while every module is off");

			// Auto Target picks the nearest hostile mob, not the closer cow, golem or named husk.
			context.runOnClient(minecraft -> world.modules.autoTarget.setEnabled(true));
			context.waitTicks(20);
			check(targetIs(context, "near"), "Auto Target picks the nearest hostile mob");
			context.takeScreenshot("target-panel");

			// Kill Aura finishes it off and leaves the rest alone.
			context.runOnClient(minecraft -> world.modules.killAura.setEnabled(true));
			context.waitTicks(120);
			check(world.count("near") == 0, "Kill Aura kills the husk in reach");
			check(world.count("far") == 1, "Kill Aura leaves the husk out of reach");
			check(world.count("cow") == 1, "Kill Aura leaves passive mobs by default");
			check(world.count("golem") == 1, "Kill Aura leaves neutral mobs by default");
			check(world.count("named") == 1, "Kill Aura spares named mobs by default");
			check(targetIs(context, "far"), "Auto Target moves on to the next nearest mob");

			// Changing the target groups changes who gets hit.
			context.runOnClient(minecraft -> {
				world.modules.killAura.rules.kinds.choose(TargetKind.HOSTILE);
				world.modules.killAura.rules.kinds.choose(TargetKind.PASSIVE);
			});
			context.waitTicks(80);
			check(world.count("cow") == 0, "Kill Aura attacks passive mobs when told to");
			check(world.count("named") == 1, "The named husk is still there");

			// A wall blocks the line of sight.
			context.runOnClient(minecraft -> world.modules.killAura.rules.kinds.reset());
			world.command("fill -1 -60 2 2 -57 2 minecraft:stone");
			summon(world, "husk", 0.5, 3.6, "hidden", "");
			context.waitTicks(80);
			check(world.count("hidden") == 1, "Kill Aura does not hit through walls by default");
			context.runOnClient(minecraft -> world.modules.killAura.rules.needsSight.set(false));
			context.waitTicks(120);
			check(world.count("hidden") == 0, "Kill Aura hits through walls when line of sight is off");
		}
	}

	private static void summon(World world, String type, double x, double z, String tag, String extra) {
		world.command("summon %s %s %s %s {%s,Tags:[\"%s\"]%s}".formatted(type, x, GROUND, z, STILL, tag, extra));
	}

	/** Scoreboard tags are not sent to the client, so compare entity ids with the server's copy. */
	private static boolean targetIs(ClientGameTestContext context, String tag) {
		return context.computeOnClient(minecraft -> {
			LivingEntity target = dev.bloodlust.Bloodlust.modules().autoTarget.target();
			return target != null && serverTags(minecraft, target.getId()).contains(tag);
		});
	}

	private static java.util.Set<String> serverTags(Minecraft minecraft, int id) {
		return minecraft.getSingleplayerServer().overworld().getEntity(id).getTags();
	}
}
