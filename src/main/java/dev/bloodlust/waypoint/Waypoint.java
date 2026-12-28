package dev.bloodlust.waypoint;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A named place.
 *
 * @param dimension id of the dimension it is in, such as {@code minecraft:overworld}
 * @param death whether the game put it there because the player died
 */
public record Waypoint(String name, BlockPos pos, String dimension, boolean visible, boolean death) {
	public static Waypoint at(String name, BlockPos pos, Level level, boolean death) {
		return new Waypoint(name, pos.immutable(), idOf(level), true, death);
	}

	public Waypoint withVisible(boolean nowVisible) {
		return new Waypoint(name, pos, dimension, nowVisible, death);
	}

	public boolean isIn(Level level) {
		return dimension.equals(idOf(level));
	}

	/** Where its label floats: at the height of a player's head. */
	public Vec3 labelPosition() {
		return Vec3.atBottomCenterOf(pos).add(0, 1.6, 0);
	}

	/** "The Nether" for {@code minecraft:the_nether}. */
	public String dimensionName() {
		StringBuilder name = new StringBuilder();

		for (String word : dimension.substring(dimension.indexOf(':') + 1).split("_")) {
			if (!word.isEmpty()) {
				name.append(name.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
			}
		}

		return name.toString();
	}

	private static String idOf(Level level) {
		return level.dimension().identifier().toString();
	}
}
