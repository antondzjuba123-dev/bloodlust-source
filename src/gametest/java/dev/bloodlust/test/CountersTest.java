package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.ModuleManager;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.zombie.Husk;

/** The panels that count and time things: Combo Counter, Reach Display, Item Counter, Stopwatch and TNT Timer. */
public final class CountersTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			testHits(context, world);
			testItems(context, world);
			testStopwatch(context, world);
			testTnt(context, world);
		}
	}

	private static void testHits(ClientGameTestContext context, World world) {
		ModuleManager modules = world.modules;
		world.teleport(0.5, GROUND, 0.5);
		world.command("summon husk 0.5 -60 3.0 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
		world.enable(modules.comboCounter);
		world.enable(modules.reachDisplay);
		context.waitTicks(10);
		check(valueOf(context, modules.reachDisplay, "Last hit").equals("None yet"), "Reach Display starts empty");

		hitHusk(context);
		hitHusk(context);
		context.waitTicks(15);
		check(modules.comboCounter.combo() == 1, "Two swings of which one lands count once, not " + modules.comboCounter.combo());
		hitHusk(context);
		context.waitTicks(15);
		check(modules.comboCounter.combo() == 2, "The next hit makes it two, not " + modules.comboCounter.combo());
		// The husk is 0.6 wide and starts 2.2 blocks in front of the player's eyes, at their height.
		checkBetween(modules.reachDisplay.last(), 2.1, 2.3, "Distance Reach Display measures");
		context.takeScreenshot("counters");

		world.command("damage @p 1");
		context.waitTicks(5);
		check(modules.comboCounter.combo() == 0, "Getting hit ends the combo");
		check(valueOf(context, modules.comboCounter, "Best").equals("2"), "The best combo is remembered");
		world.command("kill @e[type=!player]");
		world.disable(modules.comboCounter);
		world.disable(modules.reachDisplay);
	}

	private static void hitHusk(ClientGameTestContext context) {
		context.runOnClient(minecraft -> {
			for (Entity entity : minecraft.level.entitiesForRendering()) {
				if (entity instanceof Husk) {
					minecraft.gameMode.attack(minecraft.player, entity);
					return;
				}
			}

			throw new AssertionError("There is no husk to hit");
		});
	}

	private static void testItems(ClientGameTestContext context, World world) {
		ModuleManager modules = world.modules;
		world.give("hotbar.3", "minecraft:arrow 20");
		world.give("inventory.4", "minecraft:arrow 12");
		world.give("weapon.offhand", "minecraft:totem_of_undying");
		world.selectSlot(3);
		world.enable(modules.itemCounter);
		context.waitTicks(5);
		check(valueOf(context, modules.itemCounter, "Arrows").equals("32"), "Item Counter adds up every stack");
		check(valueOf(context, modules.itemCounter, "Totems").equals("1"), "Item Counter sees the off hand");
		check(valueOf(context, modules.itemCounter, "Arrow").equals("32"), "Item Counter shows what you hold");
		context.takeScreenshot("item-counter");
		context.runOnClient(minecraft -> modules.itemCounter.hideEmpty.set(true));
		check(context.computeOnClient(minecraft -> modules.itemCounter.facts().size()) == 3, "Empty rows can be left out");
		world.disable(modules.itemCounter);
	}

	private static void testStopwatch(ClientGameTestContext context, World world) {
		ModuleManager modules = world.modules;
		world.enable(modules.stopwatch);
		context.waitTicks(5);
		check(valueOf(context, modules.stopwatch, "Time").startsWith("00:"), "Stopwatch counts up from zero");
		context.runOnClient(minecraft -> modules.stopwatch.countDown.set(true));
		check(valueOf(context, modules.stopwatch, "Left").startsWith("04:"), "Stopwatch counts down from five minutes");
		world.disable(modules.stopwatch);
	}

	private static void testTnt(ClientGameTestContext context, World world) {
		ModuleManager modules = world.modules;
		world.enable(modules.tntTimer);
		world.command("summon tnt 0.5 -60 8.5 {fuse:400}");
		context.waitTicks(10);
		check(modules.tntTimer.found() == 1, "TNT Timer finds lit TNT");
		context.takeScreenshot("tnt-timer");
		world.command("kill @e[type=!player]");
		context.waitTicks(5);
		check(modules.tntTimer.found() == 0, "TNT Timer forgets TNT that is gone");
		world.disable(modules.tntTimer);
	}

	private static String valueOf(ClientGameTestContext context, FactSource panel, String label) {
		List<Fact> facts = context.computeOnClient(minecraft -> panel.facts());
		return facts.stream().filter(fact -> fact.label().equals(label)).map(Fact::value).findFirst().orElse("missing in " + facts);
	}
}
