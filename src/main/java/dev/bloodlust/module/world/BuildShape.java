package dev.bloodlust.module.world;

import dev.bloodlust.setting.Labeled;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** What Auto Build can put up. */
public enum BuildShape implements Labeled {
	WALL("Wall"),
	FLOOR("Floor"),
	PILLAR("Pillar"),
	STEPS("Steps"),
	SHELTER("Shelter");

	private static final int SHELTER_RADIUS = 2;
	private static final int SHELTER_HEIGHT = 3;

	private final String label;

	BuildShape(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}

	/**
	 * Every block of the shape, from the bottom to the top.
	 *
	 * @param start the middle of the shape's first row
	 * @param ahead the direction the player looks
	 * @param feet where the player stands, which is the middle of a shelter
	 */
	List<BlockPos> plan(BlockPos start, Direction ahead, BlockPos feet, int width, int height) {
		List<BlockPos> blocks = new ArrayList<>();

		switch (this) {
			case WALL -> {
				for (int y = 0; y < height; y++) {
					addRow(blocks, start.above(y), ahead, width);
				}
			}
			case FLOOR -> {
				for (int i = 0; i < height; i++) {
					addRow(blocks, start.relative(ahead, i), ahead, width);
				}
			}
			case PILLAR -> {
				for (int y = 0; y < height; y++) {
					blocks.add(start.above(y));
				}
			}
			case STEPS -> {
				for (int i = 0; i < height; i++) {
					addRow(blocks, start.relative(ahead, i).above(i), ahead, width);
				}
			}
			case SHELTER -> addShelter(blocks, feet);
		}

		return blocks;
	}

	private static void addRow(List<BlockPos> blocks, BlockPos middle, Direction ahead, int width) {
		for (int i = 0; i < width; i++) {
			blocks.add(middle.relative(ahead.getClockWise(), i - width / 2));
		}
	}

	private static void addShelter(List<BlockPos> blocks, BlockPos feet) {
		for (int y = 0; y <= SHELTER_HEIGHT; y++) {
			for (int x = -SHELTER_RADIUS; x <= SHELTER_RADIUS; x++) {
				for (int z = -SHELTER_RADIUS; z <= SHELTER_RADIUS; z++) {
					if (y == SHELTER_HEIGHT || Math.abs(x) == SHELTER_RADIUS || Math.abs(z) == SHELTER_RADIUS) {
						blocks.add(feet.offset(x, y, z));
					}
				}
			}
		}
	}
}
