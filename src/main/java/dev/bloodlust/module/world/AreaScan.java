package dev.bloodlust.module.world;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Looks at every block in a box around the player, a little in each tick, so that a big area never holds up the game.
 * The last complete result stays in place while the next round is under way.
 */
final class AreaScan<T> {
	/** About this long in each tick. */
	private static final long NANOS_PER_TICK = 1_500_000;
	/** Asking the clock takes time as well, so it is only asked after this many blocks. */
	private static final int BLOCKS_PER_CLOCK_CHECK = 64;

	private final int ticksBetweenRounds;
	private final int limit;
	private final List<T> collecting = new ArrayList<>();
	private List<T> result = List.of();
	private @Nullable Iterator<BlockPos> round;
	private @Nullable Level level;
	private int untilNextRound;

	/** @param limit a round ends early once it found this many */
	AreaScan(int ticksBetweenRounds, int limit) {
		this.ticksBetweenRounds = ticksBetweenRounds;
		this.limit = limit;
	}

	/** What the last complete round found. */
	List<T> result() {
		return result;
	}

	/**
	 * Runs every tick. The box reaches {@code reach} blocks to the sides and {@code height} up and down.
	 *
	 * @return whether a round was completed, so {@link #result()} is new
	 */
	boolean tick(Level level, BlockPos center, int reach, int height, Check<T> check) {
		if (level != this.level) {
			reset();
			this.level = level;
		}

		if (round == null) {
			if (untilNextRound-- > 0) {
				return false;
			}

			round = BlockPos.betweenClosed(center.offset(-reach, -height, -reach), center.offset(reach, height, reach))
					.iterator();
			collecting.clear();
		}

		long end = System.nanoTime() + NANOS_PER_TICK;
		int sinceClockCheck = 0;

		while (round.hasNext() && collecting.size() < limit) {
			check.check(level, round.next(), collecting);

			if (++sinceClockCheck == BLOCKS_PER_CLOCK_CHECK) {
				sinceClockCheck = 0;

				if (System.nanoTime() >= end) {
					return false;
				}
			}
		}

		result = List.copyOf(collecting);
		collecting.clear();
		round = null;
		untilNextRound = ticksBetweenRounds;
		return true;
	}

	void reset() {
		result = List.of();
		collecting.clear();
		round = null;
		level = null;
		untilNextRound = 0;
	}

	@FunctionalInterface
	interface Check<T> {
		/** Adds what is at this place to {@code found}, if anything. The position changes afterwards, so keep a copy. */
		void check(Level level, BlockPos pos, List<T> found);
	}
}
