package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;

/** Everything that mines, places, eats, fights with or moves items. */
public final class HandsTest implements FabricClientGameTest {
	/** The block right in front of the player's eyes when they stand at (0.5, 0.5) and look south. */
	private static final int EYE_LEVEL = -59;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			testAutoTool(context, world);
			testFastBreak(context, world);
			testReach(context, world);
			testFastPlace(context, world);
			testAutoEat(context, world);
			testAutoTotem(context, world);
			testAutoWeapon(context, world);
		}
	}

	private static void testAutoTool(ClientGameTestContext context, World world) {
		world.give("hotbar.0", "minecraft:diamond_sword");
		world.give("hotbar.1", "minecraft:golden_pickaxe");
		world.give("hotbar.2", "minecraft:iron_pickaxe");
		world.give("hotbar.3", "minecraft:iron_shovel");
		world.selectSlot(0);
		world.enable(world.modules.autoTool);

		checkTool(context, world, "stone", 1, "the fastest pickaxe");
		checkTool(context, world, "diamond_ore", 2, "the pickaxe that makes diamonds drop");
		checkTool(context, world, "dirt", 3, "the shovel");

		world.give("hotbar.1", "minecraft:golden_pickaxe[damage=30]");
		checkTool(context, world, "stone", 2, "another pickaxe when the first is worn out");
		world.disable(world.modules.autoTool);
	}

	private static void checkTool(ClientGameTestContext context, World world, String block, int slot, String what) {
		world.command("setblock 0 " + EYE_LEVEL + " 2 minecraft:" + block);
		context.waitTicks(3);
		world.input.holdKey(options -> options.keyAttack);
		context.waitTicks(2);
		int used = world.selectedSlot();
		context.waitTicks(40);
		world.input.releaseKey(options -> options.keyAttack);
		context.waitTicks(5);
		check(used == slot, "Auto Tool uses " + what + " for " + block);
		check(world.block(0, EYE_LEVEL, 2).isAir(), "The " + block + " is gone on the server too");
		check(world.selectedSlot() == 0, "Auto Tool goes back to the sword after mining " + block);
	}

	private static void testFastBreak(ClientGameTestContext context, World world) {
		// Stone takes 150 ticks by hand.
		world.command("clear @a");
		world.command("setblock 0 " + EYE_LEVEL + " 2 minecraft:stone");
		context.waitTicks(3);
		world.input.holdKeyFor(options -> options.keyAttack, 40);
		check(world.block(0, EYE_LEVEL, 2).is(Blocks.STONE), "Stone does not break in 2 seconds by hand");

		context.runOnClient(minecraft -> world.modules.fastBreak.multiplier.set(10.0));
		world.enable(world.modules.fastBreak);
		world.input.holdKeyFor(options -> options.keyAttack, 25);
		context.waitTicks(5);
		check(world.block(0, EYE_LEVEL, 2).isAir(), "Fast Break at 10x breaks it, and the server agrees");
		world.disable(world.modules.fastBreak);
		float normal = world.onServer(player -> player.getDestroySpeed(Blocks.STONE.defaultBlockState()));
		checkBetween(normal, 1, 1, "Mining speed on the server after switching off");
	}

	private static void testReach(ClientGameTestContext context, World world) {
		world.command("setblock 0 " + EYE_LEVEL + " 7 minecraft:dirt");
		context.waitTicks(3);
		check(hit(context) == HitResult.Type.MISS, "A block 6.5 blocks away is out of normal reach");
		world.enable(world.modules.reach);
		check(hit(context) == HitResult.Type.BLOCK, "Reach gets to it");
		world.input.holdKeyFor(options -> options.keyAttack, 30);
		context.waitTicks(5);
		check(world.block(0, EYE_LEVEL, 7).isAir(), "The server lets Reach break it");

		world.command("summon husk 0.5 -60 4.9 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"arm\"]}");
		context.waitTicks(15);
		world.input.pressKey(options -> options.keyAttack);
		context.waitTicks(5);
		check(huskHealth(world, "arm") < 20, "Reach hits a mob 4 blocks away");
		world.disable(world.modules.reach);
		check(hit(context) == HitResult.Type.MISS, "Without Reach the same mob is too far away");
		world.command("kill @e[type=husk]");
	}

	private static HitResult.Type hit(ClientGameTestContext context) {
		return context.computeOnClient(minecraft -> minecraft.hitResult.getType());
	}

	private static float huskHealth(World world, String tag) {
		return world.onServer(player -> {
			for (var entity : player.level().getAllEntities()) {
				if (entity instanceof Husk husk && husk.getTags().contains(tag)) {
					return husk.getHealth();
				}
			}

			return 0F;
		});
	}

	private static void testFastPlace(ClientGameTestContext context, World world) {
		world.give("hotbar.0", "minecraft:oak_planks 64");
		world.selectSlot(0);
		world.command("setblock 0 " + EYE_LEVEL + " 4 minecraft:stone");
		context.waitTicks(5);
		int normal = placeFor(context, world, 4);
		world.enable(world.modules.fastPlace);
		int fast = placeFor(context, world, 4);
		check(normal == 1 && fast == 3, "Blocks placed in 4 ticks: " + normal + " normally, " + fast + " with Fast Place");
		world.disable(world.modules.fastPlace);
		world.command("fill 0 " + EYE_LEVEL + " 1 0 " + EYE_LEVEL + " 4 minecraft:air");
	}

	/** Builds from a wall towards the player. Returns how many blocks the server has afterwards. */
	private static int placeFor(ClientGameTestContext context, World world, int ticks) {
		world.input.holdKeyFor(options -> options.keyUse, ticks);
		context.waitTicks(5);
		int placed = 0;

		for (int z = 1; z <= 3; z++) {
			placed += world.block(0, EYE_LEVEL, z).is(Blocks.OAK_PLANKS) ? 1 : 0;
		}

		world.command("fill 0 " + EYE_LEVEL + " 1 0 " + EYE_LEVEL + " 3 minecraft:air");
		context.waitTicks(5);
		return placed;
	}

	private static void testAutoEat(ClientGameTestContext context, World world) {
		world.command("clear @a");
		world.give("hotbar.0", "minecraft:diamond_sword");
		world.give("hotbar.2", "minecraft:bread 5");
		world.give("hotbar.3", "minecraft:cooked_beef 5");
		world.give("hotbar.4", "minecraft:enchanted_golden_apple 5");
		world.give("hotbar.5", "minecraft:rotten_flesh 5");
		world.selectSlot(0);
		world.enable(world.modules.autoEat);

		setFood(context, world, 17);
		context.waitTicks(50);
		check(count(world, Items.COOKED_BEEF) == 5, "Auto Eat waits until you are hungry enough");

		setFood(context, world, 12);
		context.waitTicks(10);
		check(context.computeOnClient(minecraft -> minecraft.player.isUsingItem()), "Auto Eat starts eating");
		context.waitTicks(40);
		check(count(world, Items.COOKED_BEEF) == 4 && food(world) == 20, "Auto Eat eats one steak, the best food");
		check(world.selectedSlot() == 0, "Auto Eat goes back to the sword");

		world.command("clear @a minecraft:cooked_beef");
		world.command("clear @a minecraft:bread");
		setFood(context, world, 10);
		context.waitTicks(60);
		check(count(world, Items.ENCHANTED_GOLDEN_APPLE) == 5 && count(world, Items.ROTTEN_FLESH) == 5,
				"Auto Eat leaves golden apples and rotten flesh alone");
		context.runOnClient(minecraft -> world.modules.autoEat.skipRisky.set(false));
		context.waitTicks(50);
		check(count(world, Items.ROTTEN_FLESH) < 5, "Auto Eat eats rotten flesh when told to");
		world.disable(world.modules.autoEat);
		world.command("effect clear @a");
		setFood(context, world, 20);
	}

	private static void setFood(ClientGameTestContext context, World world, int level) {
		world.onServer(player -> {
			player.getFoodData().setFoodLevel(level);
			return true;
		});
		context.waitTicks(3);
	}

	private static int food(World world) {
		return world.onServer(player -> player.getFoodData().getFoodLevel());
	}

	private static int count(World world, Item item) {
		return world.onServer(player -> player.getInventory().countItem(item));
	}

	private static void testAutoTotem(ClientGameTestContext context, World world) {
		world.command("clear @a");
		world.give("weapon.offhand", "minecraft:shield");
		world.give("inventory.4", "minecraft:totem_of_undying");
		world.give("hotbar.7", "minecraft:totem_of_undying");
		context.runOnClient(minecraft -> world.modules.autoTotem.replace.set(false));
		world.enable(world.modules.autoTotem);
		context.waitTicks(5);
		check(offHand(world) == Items.SHIELD, "Auto Totem leaves the shield when it may not replace items");

		context.runOnClient(minecraft -> world.modules.autoTotem.replace.set(true));
		context.waitTicks(5);
		check(offHand(world) == Items.TOTEM_OF_UNDYING, "Auto Totem puts a totem in the off hand");
		check(count(world, Items.SHIELD) == 1, "The shield is still in the inventory");
		check(world.onServer(player -> player.getInventory().getItem(7).is(Items.TOTEM_OF_UNDYING)),
				"Auto Totem uses the hotbar last");

		world.command("damage @p 100");
		context.waitTicks(10);
		check(world.health() > 0 && count(world, Items.TOTEM_OF_UNDYING) == 1, "The totem saves the player and is used up");
		check(offHand(world) == Items.TOTEM_OF_UNDYING,
				"Auto Totem puts in the next one");
		world.disable(world.modules.autoTotem);
		world.command("effect clear @a");
		world.command("effect give @a minecraft:instant_health 1 10");
	}

	private static Item offHand(World world) {
		return world.onServer(player -> player.getInventory().getItem(Inventory.SLOT_OFFHAND).getItem());
	}

	private static void testAutoWeapon(ClientGameTestContext context, World world) {
		world.command("clear @a");
		world.give("hotbar.0", "minecraft:stick");
		world.give("hotbar.1", "minecraft:diamond_axe");
		world.give("hotbar.2", "minecraft:diamond_sword");
		world.give("hotbar.3", "minecraft:iron_sword[enchantments={\"minecraft:sharpness\":5}]");
		world.selectSlot(0);
		world.teleport(0.5, GROUND, 0.5);
		world.enable(world.modules.autoWeapon);
		context.waitTicks(10);
		check(world.selectedSlot() == 0, "Auto Weapon does nothing without a fight");

		world.command("summon husk 0.5 -60 3 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"foe\"]}");
		world.enable(world.modules.killAura);
		context.waitTicks(5);
		check(world.selectedSlot() == 3, "Auto Weapon counts Sharpness and picks the strongest sword");
		context.waitTicks(60);
		check(world.count("foe") == 0, "Kill Aura wins the fight with it");
		world.disable(world.modules.killAura);

		world.give("hotbar.3", "minecraft:air");
		world.selectSlot(0);
		world.command("summon husk 0.5 -60 3 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"foe\"]}");
		context.waitTicks(10);
		world.input.pressKey(options -> options.keyAttack);
		context.waitTicks(3);
		check(world.selectedSlot() == 2, "Auto Weapon also works for your own clicks");
		world.command("kill @e[type=husk]");
	}
}
