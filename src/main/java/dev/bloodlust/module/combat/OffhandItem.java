package dev.bloodlust.module.combat;

import dev.bloodlust.setting.Labeled;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What Auto Offhand holds when there is no reason for a totem. */
public enum OffhandItem implements Labeled {
	SHIELD("Shield"),
	CRYSTAL("End crystal"),
	GOLDEN_APPLE("Golden apple");

	private final String label;

	OffhandItem(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}

	boolean matches(ItemStack stack) {
		return switch (this) {
			case SHIELD -> stack.is(Items.SHIELD);
			case CRYSTAL -> stack.is(Items.END_CRYSTAL);
			case GOLDEN_APPLE -> stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE);
		};
	}
}
