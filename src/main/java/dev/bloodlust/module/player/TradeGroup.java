package dev.bloodlust.module.player;

import dev.bloodlust.setting.Labeled;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ready-made lists of things Auto Trade can buy. They look at what the villager hands over. */
public enum TradeGroup implements Labeled {
	ENCHANTED_BOOKS("Enchanted books", stack -> stack.is(Items.ENCHANTED_BOOK)),
	TOOLS("Tools and weapons", stack -> stack.has(DataComponents.TOOL) || stack.has(DataComponents.WEAPON)),
	ARMOR("Armor", stack -> stack.has(DataComponents.EQUIPPABLE) && stack.isDamageableItem()),
	FOOD("Food", stack -> stack.has(DataComponents.FOOD)),
	EMERALDS("Emeralds", stack -> stack.is(Items.EMERALD));

	private final String label;
	private final Predicate<ItemStack> items;

	TradeGroup(String label, Predicate<ItemStack> items) {
		this.label = label;
		this.items = items;
	}

	@Override
	public String label() {
		return label;
	}

	boolean contains(ItemStack stack) {
		return items.test(stack);
	}
}
