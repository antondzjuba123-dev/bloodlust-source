package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.InventoryMoves;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;

/** Wears the best armour in the inventory. Waits while any screen is open, so it never fights with your own clicks. */
public final class AutoArmorModule extends Module {
	/** From top to bottom, in the order of the armour slots in the inventory screen. */
	private static final EquipmentSlot[] SLOTS =
			{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final int NOT_FOUND = -1;
	private static final int TICKS_BETWEEN_CHANGES = 4;
	/** Toughness only matters against strong hits, so it mostly decides between otherwise equal pieces. */
	private static final double TOUGHNESS_WEIGHT = 0.25;

	public final BooleanSetting keepSpecial = add(new BooleanSetting("keep_special", "Keep elytra and masks on", true));
	public final BooleanSetting spareWornOut = add(new BooleanSetting("spare_worn_out", "Take off before it breaks", true));

	private int pause;

	public AutoArmorModule() {
		super("auto_armor", "Auto Armor", "Wears your best armour", Category.COMBAT, Icon.SHIRT);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (pause > 0) {
			pause--;
			return;
		}

		if (Minecraft.getInstance().screen != null || !InventoryMoves.isReady(player)) {
			return;
		}

		for (int i = 0; i < SLOTS.length; i++) {
			int better = findBetter(player, SLOTS[i]);

			if (better != NOT_FOUND) {
				InventoryMoves.carry(player, InventoryMoves.menuSlot(better), InventoryMenu.ARMOR_SLOT_START + i);
				pause = TICKS_BETWEEN_CHANGES;
				return;
			}
		}
	}

	private int findBetter(LocalPlayer player, EquipmentSlot slot) {
		ItemStack worn = player.getItemBySlot(slot);

		if (isCursed(worn) || keepSpecial.get() && !worn.isEmpty() && armor(worn, slot) == 0) {
			return NOT_FOUND;
		}

		Inventory inventory = player.getInventory();
		int best = NOT_FOUND;
		double bestScore = score(player, worn, slot) + 0.01;

		for (int i = 0; i < inventory.getNonEquipmentItems().size(); i++) {
			ItemStack stack = inventory.getItem(i);

			if (fits(player, stack, slot) && !isCursed(stack) && score(player, stack, slot) > bestScore) {
				best = i;
				bestScore = score(player, stack, slot);
			}
		}

		return best;
	}

	private static boolean fits(LocalPlayer player, ItemStack stack, EquipmentSlot slot) {
		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		return equippable != null && equippable.slot() == slot && equippable.canBeEquippedBy(player.getType());
	}

	/** Once worn, an item like this can't be taken off again. */
	private static boolean isCursed(ItemStack stack) {
		return EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
	}

	/** One armour point and one level of Protection both take about 4% off a hit. */
	private double score(LocalPlayer player, ItemStack stack, EquipmentSlot slot) {
		double armor = armor(stack, slot);

		if (armor == 0 || spareWornOut.get() && ItemStats.isWornOut(stack)) {
			return 0;
		}

		return armor + TOUGHNESS_WEIGHT * ItemStats.bonus(stack, slot, Attributes.ARMOR_TOUGHNESS)
				+ ItemStats.level(player.registryAccess(), stack, Enchantments.PROTECTION);
	}

	private static double armor(ItemStack stack, EquipmentSlot slot) {
		return ItemStats.bonus(stack, slot, Attributes.ARMOR);
	}

	@Override
	protected void onDeactivate() {
		pause = 0;
	}
}
