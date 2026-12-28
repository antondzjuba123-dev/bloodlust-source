package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

/** Picks the hotbar weapon that deals the most damage over time. */
public final class AutoWeaponModule extends Module {
	/** A mob can't be hurt again for half a second, so hitting faster than this gains nothing. */
	private static final double MAX_USEFUL_HITS_PER_SECOND = 2.0;

	public AutoWeaponModule() {
		super("auto_weapon", "Auto Weapon", "Draws your best weapon", Category.COMBAT, Icon.AXE);
	}

	/** Takes out the best weapon. Returns true if that changed the held item. */
	public boolean prepare(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		// Mining wins over fighting, or Auto Tool and this module would keep swapping the item back and forth.
		if (!isActive() || minecraft.gameMode == null || minecraft.gameMode.isDestroying()) {
			return false;
		}

		Inventory inventory = player.getInventory();
		int best = inventory.getSelectedSlot();
		double bestDamage = damagePerSecond(player, inventory.getItem(best)) + 0.01;

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			double damage = damagePerSecond(player, inventory.getItem(slot));

			if (damage > bestDamage) {
				best = slot;
				bestDamage = damage;
			}
		}

		if (best == inventory.getSelectedSlot()) {
			return false;
		}

		inventory.setSelectedSlot(best);
		return true;
	}

	private static double damagePerSecond(LocalPlayer player, ItemStack stack) {
		// Spears use their own kind of attack, which this module does not handle.
		if (stack.has(DataComponents.PIERCING_WEAPON) || ItemStats.isWornOut(stack)) {
			return 0;
		}

		double damage = player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)
				+ ItemStats.bonus(stack, Attributes.ATTACK_DAMAGE) + sharpness(player, stack);
		double speed = player.getAttributeBaseValue(Attributes.ATTACK_SPEED)
				+ ItemStats.bonus(stack, Attributes.ATTACK_SPEED);
		return damage * Math.min(speed, MAX_USEFUL_HITS_PER_SECOND);
	}

	private static double sharpness(LocalPlayer player, ItemStack stack) {
		int level = ItemStats.level(player.registryAccess(), stack, Enchantments.SHARPNESS);
		return level == 0 ? 0 : 0.5 + 0.5 * level;
	}
}
