package dev.bloodlust.module.player;

import dev.bloodlust.setting.Labeled;
import java.util.function.Predicate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;

/** The kinds of plants Auto Bonemeal feeds. */
public enum BonemealTarget implements Labeled {
	CROPS("Crops", block -> block instanceof CropBlock || block instanceof StemBlock || block instanceof PitcherCropBlock
			|| block instanceof CocoaBlock || block instanceof SweetBerryBushBlock),
	SAPLINGS("Saplings", block -> block instanceof SaplingBlock || block instanceof MangrovePropaguleBlock);

	private final String label;
	private final Predicate<Block> blocks;

	BonemealTarget(String label, Predicate<Block> blocks) {
		this.label = label;
		this.blocks = blocks;
	}

	@Override
	public String label() {
		return label;
	}

	boolean contains(Block block) {
		return blocks.test(block);
	}
}
