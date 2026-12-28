package dev.bloodlust.module.movement;

import dev.bloodlust.Bloodlust;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.Equippable;

/**
 * Swaps your chestplate and your elytra, then switches itself off. Switch it on again to swap back. It waits while any
 * screen is open, so it never fights with your own clicks.
 */
public final class ElytraSwapModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final int CHEST_MENU_SLOT = InventoryMenu.ARMOR_SLOT_START + 1;
	/** Standing still for this long counts as having landed. */
	private static final int TICKS_ON_GROUND = 5;
	private static final double TOUGHNESS_WEIGHT = 0.25;

	public final BooleanSetting swapBack = add(new BooleanSetting("swap_back", "Swap back on landing", false));

	private boolean waitingToLand;
	private boolean flown;
	private int groundTicks;

	public ElytraSwapModule() {
		super("elytra_swap", "Elytra Swap", "Swaps chestplate and elytra", Category.MOVEMENT, Icon.SORT);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (waitingToLand) {
			flown |= player.isFallFlying();
			groundTicks = player.onGround() && !player.isFallFlying() ? groundTicks + 1 : 0;

			if (!flown || groundTicks < TICKS_ON_GROUND) {
				return;
			}
		}

		if (Minecraft.getInstance().screen != null || !InventoryMoves.isReady(player)) {
			return;
		}

		boolean swapped = swap(player);

		if (swapped && swapBack.get() && !waitingToLand && isGlider(player.getItemBySlot(EquipmentSlot.CHEST))) {
			waitingToLand = true;
			return;
		}

		finish();
	}

	@Override
	protected void onDeactivate() {
		waitingToLand = false;
		flown = false;
		groundTicks = 0;
	}

	/** Puts on the elytra if something else is worn, and the best chestplate if the elytra is. */
	private static boolean swap(LocalPlayer player) {
		ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
		boolean wearsElytra = isGlider(worn);

		if (EnchantmentHelper.has(worn, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
			Bloodlust.toasts().warn("Elytra Swap", "What you wear can't be taken off");
			return false;
		}

		int slot = wearsElytra ? findChestplate(player) : findElytra(player);

		if (slot == NOT_FOUND) {
			Bloodlust.toasts().warn("Elytra Swap", wearsElytra ? "No chestplate in your inventory" : "No elytra in your inventory");
			return false;
		}

		InventoryMoves.carry(player, InventoryMoves.menuSlot(slot), CHEST_MENU_SLOT);
		return true;
	}

	/** Turns the module off for good, so that the next press swaps again. */
	private void finish() {
		setEnabled(false);
		Bloodlust.saveConfig();
	}

	private static int findElytra(LocalPlayer player) {
		Inventory inventory = player.getInventory();

		for (int i = 0; i < inventory.getNonEquipmentItems().size(); i++) {
			if (isElytra(inventory.getItem(i))) {
				return i;
			}
		}

		return NOT_FOUND;
	}

	private static int findChestplate(LocalPlayer player) {
		Inventory inventory = player.getInventory();
		int best = NOT_FOUND;
		double bestScore = 0;

		for (int i = 0; i < inventory.getNonEquipmentItems().size(); i++) {
			ItemStack stack = inventory.getItem(i);
			Equippable equippable = stack.get(DataComponents.EQUIPPABLE);

			if (equippable == null || equippable.slot() != EquipmentSlot.CHEST || stack.has(DataComponents.GLIDER)
					|| !equippable.canBeEquippedBy(player.getType())) {
				continue;
			}

			double score = ItemStats.bonus(stack, EquipmentSlot.CHEST, Attributes.ARMOR) + TOUGHNESS_WEIGHT
					* ItemStats.bonus(stack, EquipmentSlot.CHEST, Attributes.ARMOR_TOUGHNESS);

			if (best == NOT_FOUND || score > bestScore) {
				best = i;
				bestScore = score;
			}
		}

		return best;
	}

	private static boolean isGlider(ItemStack stack) {
		return stack.has(DataComponents.GLIDER);
	}

	/** One that can still be used to glide, so a worn-out one doesn't count. */
	private static boolean isElytra(ItemStack stack) {
		return LivingEntity.canGlideUsing(stack, EquipmentSlot.CHEST);
	}
}
