package dev.bloodlust.module.world;

import dev.bloodlust.setting.Labeled;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/** The groups of blocks X-Ray can show, with the colour it outlines them in. */
public enum OreGroup implements Labeled {
	DIAMOND("Diamond", 0x5CE9E4, ore(BlockTags.DIAMOND_ORES)),
	EMERALD("Emerald", 0x3DE07A, ore(BlockTags.EMERALD_ORES)),
	GOLD("Gold", 0xFFD042, ore(BlockTags.GOLD_ORES).or(any(Blocks.RAW_GOLD_BLOCK, Blocks.GILDED_BLACKSTONE))),
	IRON("Iron", 0xF0C4A6, ore(BlockTags.IRON_ORES).or(any(Blocks.RAW_IRON_BLOCK))),
	COPPER("Copper", 0xE8824F, ore(BlockTags.COPPER_ORES).or(any(Blocks.RAW_COPPER_BLOCK))),
	REDSTONE("Redstone", 0xFF4A42, ore(BlockTags.REDSTONE_ORES)),
	LAPIS("Lapis", 0x5B82FF, ore(BlockTags.LAPIS_ORES)),
	COAL("Coal", 0x9AA0B4, ore(BlockTags.COAL_ORES)),
	DEBRIS("Ancient debris", 0xFF9E80, any(Blocks.ANCIENT_DEBRIS)),
	QUARTZ("Quartz", 0xF4EDE6, any(Blocks.NETHER_QUARTZ_ORE)),
	AMETHYST("Amethyst", 0xB98AFF, any(Blocks.AMETHYST_BLOCK, Blocks.BUDDING_AMETHYST, Blocks.AMETHYST_CLUSTER)),
	STORAGE("Storage", 0xFFB454, block -> block instanceof AbstractChestBlock || block instanceof BarrelBlock
			|| block instanceof ShulkerBoxBlock),
	SPAWNERS("Spawners", 0xFF6B81, any(Blocks.SPAWNER, Blocks.TRIAL_SPAWNER, Blocks.VAULT)),
	PORTALS("Portals", 0xA55CFF, any(Blocks.END_PORTAL_FRAME, Blocks.END_PORTAL, Blocks.NETHER_PORTAL)),
	LAVA("Lava", 0xFF7A1F, any(Blocks.LAVA)),
	WATER("Water", 0x4F9BFF, any(Blocks.WATER));

	private final String label;
	private final int rgb;
	private final Predicate<Block> blocks;

	OreGroup(String label, int rgb, Predicate<Block> blocks) {
		this.label = label;
		this.rgb = rgb;
		this.blocks = blocks;
	}

	private static Predicate<Block> ore(TagKey<Block> tag) {
		return block -> block.defaultBlockState().is(tag);
	}

	private static Predicate<Block> any(Block... blocks) {
		Set<Block> set = Set.of(blocks);
		return set::contains;
	}

	@Override
	public String label() {
		return label;
	}

	int rgb() {
		return rgb;
	}

	boolean contains(Block block) {
		return blocks.test(block);
	}

	/** Every block in these groups, in a set that is safe to read from any thread. */
	static Set<Block> blocksOf(Set<OreGroup> groups) {
		return Collections.unmodifiableSet(lookUp(groups).keySet());
	}

	/** Every block in these groups, with the group it is in. */
	static Map<Block, OreGroup> lookUp(Set<OreGroup> groups) {
		Map<Block, OreGroup> result = new IdentityHashMap<>();

		for (Block block : BuiltInRegistries.BLOCK) {
			groups.stream().filter(group -> group.contains(block)).findFirst()
					.ifPresent(group -> result.put(block, group));
		}

		return result;
	}
}
