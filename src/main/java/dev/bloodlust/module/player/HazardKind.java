package dev.bloodlust.module.player;

import dev.bloodlust.setting.Labeled;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/** What Hazard Guard can keep you out of. */
public enum HazardKind implements Labeled {
	CACTUS("Cactus"),
	FIRE("Fire"),
	LAVA("Lava"),
	BERRIES("Berry bushes"),
	SNOW("Powder snow"),
	WEBS("Cobwebs"),
	WATER("Water");

	private final String label;

	HazardKind(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}

	boolean matches(BlockState block) {
		return switch (this) {
			case CACTUS -> block.is(Blocks.CACTUS);
			case FIRE -> block.getBlock() instanceof BaseFireBlock || CampfireBlock.isLitCampfire(block);
			case LAVA -> block.getFluidState().is(FluidTags.LAVA);
			case BERRIES -> block.is(Blocks.SWEET_BERRY_BUSH);
			case SNOW -> block.is(Blocks.POWDER_SNOW);
			case WEBS -> block.is(Blocks.COBWEB);
			case WATER -> block.getFluidState().is(FluidTags.WATER);
		};
	}
}
