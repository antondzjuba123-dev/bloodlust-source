package dev.bloodlust.module.online;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.player.LocalPlayer;

/** Chat lines that go out one at a time with a break in between. Lines that don't fit in the queue are dropped. */
final class LineQueue {
	private final Deque<String> waiting = new ArrayDeque<>();
	private final int capacity;
	private final int gapTicks;
	private int untilNext;

	LineQueue(int capacity, double gapSeconds) {
		this.capacity = capacity;
		this.gapTicks = (int) Math.round(gapSeconds * DelayedLine.TICKS_PER_SECOND);
	}

	boolean isEmpty() {
		return waiting.isEmpty();
	}

	/** Returns false if the line was dropped. The delay only counts if nothing else is waiting. */
	boolean offer(String line, double delaySeconds) {
		if (line.isBlank() || waiting.size() >= capacity) {
			return false;
		}

		if (waiting.isEmpty() && untilNext == 0) {
			untilNext = (int) Math.round(delaySeconds * DelayedLine.TICKS_PER_SECOND);
		}

		waiting.add(line);
		return true;
	}

	void tick(LocalPlayer player) {
		if (untilNext > 0) {
			untilNext--;
		} else if (!waiting.isEmpty()) {
			ChatLine.send(player, waiting.poll());
			untilNext = gapTicks;
		}
	}

	void clear() {
		waiting.clear();
		untilNext = 0;
	}
}
