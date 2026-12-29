package dev.bloodlust.module.visuals;

import dev.bloodlust.setting.Labeled;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What Item Counter can keep an eye on. */
public enum CountedItem implements Labeled {
	TOTEMS("Totems", Items.TOTEM_OF_UNDYING),
	GOLDEN_APPLES("Golden apples", Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE),
	ARROWS("Arrows", Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW),
	PEARLS("Ender pearls", Items.ENDER_PEARL),
	CRYSTALS("End crystals", Items.END_CRYSTAL),
	EXPERIENCE("XP bottles", Items.EXPERIENCE_BOTTLE),
	ROCKETS("Rockets", Items.FIREWORK_ROCKET),
	TORCHES("Torches", Items.TORCH);

	private final String label;
	private final List<Item> items;

	CountedItem(String label, Item... items) {
		this.label = label;
		this.items = List.of(items);
	}

	@Override
	public String label() {
		return label;
	}

	boolean matches(ItemStack stack) {
		return items.stream().anyMatch(stack::is);
	}
}
