package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import dev.bloodlust.module.combat.TargetKind;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** What you wear, hold and take, and the fights that need no aura. */
public final class GearTest implements FabricClientGameTest {
	private static final String STILL = "NoAI:1b,Silent:1b,PersistenceRequired:1b";

	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			testAutoArmor(context, world);
			testGearHud(context, world);
			testAutoRefill(context, world);
			testChestLooter(context, world);
			testTriggerBot(context, world);
			testAntiKnockback(context, world);
		}
	}

	private static void testAutoArmor(ClientGameTestContext context, World world) {
		world.give("inventory.0", "minecraft:iron_chestplate");
		world.give("inventory.1", "minecraft:diamond_chestplate");
		world.give("inventory.2", "minecraft:leather_helmet");
		world.give("hotbar.5", "minecraft:iron_boots");
		world.give("inventory.3", "minecraft:netherite_leggings[enchantments={binding_curse:1}]");
		world.give("inventory.4", "minecraft:golden_leggings");
		world.enable(world.modules.autoArmor);
		context.waitTicks(40);
		check(worn(world, EquipmentSlot.CHEST) == Items.DIAMOND_CHESTPLATE, "Auto Armor wears the better chestplate");
		check(worn(world, EquipmentSlot.HEAD) == Items.LEATHER_HELMET, "Auto Armor finds a helmet in the inventory");
		check(worn(world, EquipmentSlot.FEET) == Items.IRON_BOOTS, "Auto Armor finds boots in the hotbar");
		check(worn(world, EquipmentSlot.LEGS) == Items.GOLDEN_LEGGINGS, "Auto Armor leaves cursed leggings alone");

		world.give("inventory.5", "minecraft:iron_helmet[enchantments={protection:4}]");
		context.waitTicks(15);
		check(worn(world, EquipmentSlot.HEAD) == Items.IRON_HELMET && world.count(Items.LEATHER_HELMET) == 1,
				"Auto Armor changes to a better helmet and keeps the old one");
		world.give("armor.chest", "minecraft:elytra");
		context.waitTicks(15);
		check(worn(world, EquipmentSlot.CHEST) == Items.ELYTRA, "Auto Armor keeps an elytra on");
		context.runOnClient(minecraft -> world.modules.autoArmor.keepSpecial.set(false));
		world.give("inventory.6", "minecraft:iron_chestplate");
		context.waitTicks(15);
		check(worn(world, EquipmentSlot.CHEST) == Items.IRON_CHESTPLATE, "Auto Armor takes the elytra off when told to");
		world.disable(world.modules.autoArmor);
	}

	private static Item worn(World world, EquipmentSlot slot) {
		return world.onServer(player -> player.getItemBySlot(slot).getItem());
	}

	private static void testGearHud(ClientGameTestContext context, World world) {
		world.give("weapon.mainhand", "minecraft:diamond_pickaxe[damage=1500]");
		world.give("armor.chest", "minecraft:diamond_chestplate[damage=260]");
		world.enable(world.modules.gearHud);
		world.settle();
		context.takeScreenshot("gear-hud");
		world.disable(world.modules.gearHud);
	}

	private static void testAutoRefill(ClientGameTestContext context, World world) {
		world.command("clear @a");
		world.teleport(0.5, GROUND, 0.5);
		world.give("hotbar.0", "minecraft:stone 9");
		world.give("inventory.0", "minecraft:stone 40");
		world.give("inventory.1", "minecraft:stone 10");
		world.give("hotbar.1", "minecraft:wooden_shovel[damage=58]");
		world.give("inventory.2", "minecraft:wooden_shovel[damage=30]");
		world.give("inventory.3", "minecraft:wooden_shovel[damage=3]");
		world.selectSlot(0);
		world.enable(world.modules.autoRefill);
		context.waitTicks(10);
		check(stackSize(world, 0) == 9, "Auto Refill waits until the stack is small");
		world.give("hotbar.0", "minecraft:stone 8");
		context.waitTicks(12);
		check(stackSize(world, 0) > 8 && world.count(Items.STONE) == 58, "Auto Refill tops the stack up without losing any");

		world.selectSlot(1);
		world.command("setblock 0 -59 2 minecraft:dirt");
		context.waitTicks(3);
		world.input.holdKeyFor(options -> options.keyAttack, 15);
		context.waitTicks(12);
		check(world.onServer(player -> player.getInventory().getItem(1).is(Items.WOODEN_SHOVEL)),
				"Auto Refill replaces a broken shovel");
		check(world.count(Items.WOODEN_SHOVEL) == 2, "One of the three shovels is used up");
		world.disable(world.modules.autoRefill);
	}

	private static int stackSize(World world, int slot) {
		return world.onServer(player -> player.getInventory().getItem(slot).getCount());
	}

	private static void testChestLooter(ClientGameTestContext context, World world) {
		world.command("clear @a");
		world.teleport(0.5, GROUND, 0.5);
		world.command("setblock 0 -59 2 minecraft:chest");
		world.command("item replace block 0 -59 2 container.0 with minecraft:diamond 3");
		world.command("item replace block 0 -59 2 container.13 with minecraft:emerald 5");
		world.enable(world.modules.chestLooter);
		world.input.pressKey(options -> options.keyUse);
		context.waitTicks(25);
		check(world.count(Items.DIAMOND) == 3 && world.count(Items.EMERALD) == 5, "Chest Looter takes everything");
		check(context.computeOnClient(minecraft -> minecraft.screen == null), "Chest Looter closes the empty chest");

		world.command("setblock 0 -59 2 minecraft:air");
		world.command("setblock 0 -59 2 minecraft:chest{CustomName:'Shop'}");
		world.command("item replace block 0 -59 2 container.0 with minecraft:gold_ingot 3");
		world.input.pressKey(options -> options.keyUse);
		context.waitTicks(25);
		check(world.count(Items.GOLD_INGOT) == 0, "Chest Looter takes nothing from a named chest");
		check(context.computeOnClient(minecraft -> minecraft.screen instanceof ContainerScreen), "A named chest stays open");
		context.setScreen(() -> null);
		world.disable(world.modules.chestLooter);
		world.command("setblock 0 -59 2 minecraft:air");
		world.command("kill @e[type=item]");
	}

	private static void testTriggerBot(ClientGameTestContext context, World world) {
		world.command("clear @a");
		world.give("hotbar.0", "minecraft:diamond_sword");
		world.selectSlot(0);
		world.teleport(0.5, GROUND, 0.5);
		world.command("summon villager 0.5 -60 3 {" + STILL + ",Tags:[\"friend\"]}");
		world.command("summon husk 2.5 -60 2.5 {" + STILL + ",Tags:[\"beside\"]}");
		world.enable(world.modules.triggerBot);
		context.waitTicks(80);
		check(world.count("friend") == 1, "Trigger Bot spares a villager under the crosshair");
		world.command("kill @e[tag=friend]");
		context.waitTicks(25);
		world.command("summon husk 0.5 -60 3 {" + STILL + ",Tags:[\"ahead\"]}");
		context.waitTicks(80);
		check(world.count("ahead") == 0, "Trigger Bot kills a husk under the crosshair");
		check(world.count("beside") == 1, "Trigger Bot leaves a husk it does not point at");
		world.disable(world.modules.triggerBot);
		world.command("kill @e[type=!player]");
	}

	private static void testAntiKnockback(ClientGameTestContext context, World world) {
		double normal = pushed(context, world);
		check(normal > 0.4, "A hit pushes you back");
		world.enable(world.modules.antiKnockback);
		checkBetween(pushed(context, world), 0, 0.01, "Distance pushed with Anti Knockback");
		context.runOnClient(minecraft -> world.modules.antiKnockback.sideways.set(50.0));
		checkBetween(pushed(context, world), 0.1, normal * 0.8, "Distance pushed with half of the knockback");
		world.disable(world.modules.antiKnockback);
	}

	/** Gets hit from the north and measures how far that moves the player. */
	private static double pushed(ClientGameTestContext context, World world) {
		world.teleport(0.5, GROUND, 0.5);
		context.waitTicks(20);
		world.command("damage @p 1 minecraft:mob_attack at 0.5 -60 -1");
		context.waitTicks(25);
		return world.position().distanceTo(new Vec3(0.5, GROUND, 0.5));
	}
}
