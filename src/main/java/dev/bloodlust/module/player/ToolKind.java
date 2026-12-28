package dev.bloodlust.module.player;

import java.util.List;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Tells which tools are used for the same job: any pickaxe stands in for any other pickaxe. */
final class ToolKind {
	private static final List<TagKey<Item>> KINDS = List.of(ItemTags.PICKAXES, ItemTags.AXES, ItemTags.SHOVELS,
			ItemTags.HOES, ItemTags.SWORDS, ItemTags.SPEARS);

	private ToolKind() {
	}

	/** True for two of the same item, and for two tools of the same kind. */
	static boolean same(ItemStack a, ItemStack b) {
		if (a.is(b.getItem())) {
			return true;
		}

		for (TagKey<Item> kind : KINDS) {
			if (a.is(kind) && b.is(kind)) {
				return true;
			}
		}

		return false;
	}
}
