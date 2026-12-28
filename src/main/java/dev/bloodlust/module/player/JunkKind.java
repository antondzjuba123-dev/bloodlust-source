package dev.bloodlust.module.player;

import dev.bloodlust.setting.Labeled;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** The groups of items Auto Drop can throw away. */
public enum JunkKind implements Labeled {
	STONE("Stone", Items.COBBLESTONE, Items.STONE, Items.GRANITE, Items.DIORITE, Items.ANDESITE, Items.TUFF,
			Items.COBBLED_DEEPSLATE, Items.DEEPSLATE, Items.CALCITE),
	DIRT("Dirt and gravel", Items.DIRT, Items.COARSE_DIRT, Items.ROOTED_DIRT, Items.GRAVEL),
	NETHER("Netherrack", Items.NETHERRACK, Items.BASALT, Items.SOUL_SOIL),
	BAD_FOOD("Bad food", Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.POISONOUS_POTATO),
	SEEDS("Seeds", Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS);

	private final String label;
	private final Set<Item> items;

	JunkKind(String label, Item... items) {
		this.label = label;
		this.items = Set.of(items);
	}

	@Override
	public String label() {
		return label;
	}

	boolean contains(Item item) {
		return items.contains(item);
	}
}
