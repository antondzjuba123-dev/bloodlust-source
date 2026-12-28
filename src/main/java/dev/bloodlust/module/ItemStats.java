package dev.bloodlust.module;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Reads numbers off items without having to hold them. */
public final class ItemStats {
	private static final int WORN_OUT_USES = 5;

	private ItemStats() {
	}

	/** What an item adds to an attribute while it is in the main hand, enchantments included. */
	public static double bonus(ItemStack stack, Holder<Attribute> attribute) {
		return bonus(stack, EquipmentSlot.MAINHAND, attribute);
	}

	/** What an item adds to an attribute while it is in this slot, enchantments included. */
	public static double bonus(ItemStack stack, EquipmentSlot slot, Holder<Attribute> attribute) {
		double[] total = {0};
		stack.forEachModifier(slot, (holder, modifier) -> {
			if (holder.equals(attribute) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
				total[0] += modifier.amount();
			}
		});
		return total[0];
	}

	/** Level of an enchantment on an item, or 0. */
	public static int level(RegistryAccess registries, ItemStack stack, ResourceKey<Enchantment> enchantment) {
		return registries.lookupOrThrow(Registries.ENCHANTMENT).get(enchantment)
				.map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
	}

	/** Uses left before the item breaks. Only means something for items that can wear out. */
	public static int usesLeft(ItemStack stack) {
		return stack.getMaxDamage() - stack.getDamageValue();
	}

	/** Whether an item is about to break. */
	public static boolean isWornOut(ItemStack stack) {
		return stack.isDamageableItem() && usesLeft(stack) <= WORN_OUT_USES;
	}
}
