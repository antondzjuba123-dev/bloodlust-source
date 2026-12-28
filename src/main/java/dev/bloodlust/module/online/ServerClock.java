package dev.bloodlust.module.online;

import java.util.ArrayDeque;
import java.util.Deque;

/** Measures how fast the server runs. It sends its time once per second, or less often if it can't keep up. */
public final class ServerClock {
	public static final double FULL_SPEED = 20;
	private static final int MAX_SAMPLES = 10;
	private static final double NANOS = 1e9;
	/** Changing worlds sends the time again right away, which says nothing about the speed. */
	private static final double SHORTEST_GAP = 0.25;

	private final Deque<Sample> samples = new ArrayDeque<>();
	private long lastHeard;

	public void onTime(long gameTime) {
		long now = System.nanoTime();
		Sample last = samples.peekLast();
		lastHeard = now;

		if (last != null && gameTime < last.gameTime) {
			samples.clear();
		} else if (last != null && (now - last.nanos) / NANOS < SHORTEST_GAP) {
			return;
		}

		samples.addLast(new Sample(now, gameTime));

		if (samples.size() > MAX_SAMPLES) {
			samples.removeFirst();
		}
	}

	public void reset() {
		samples.clear();
		lastHeard = 0;
	}

	/** Ticks per second over the last few seconds. Counts as full speed until there is something to measure. */
	public double ticksPerSecond() {
		if (samples.size() < 2) {
			return FULL_SPEED;
		}

		double seconds = (samples.getLast().nanos - samples.getFirst().nanos) / NANOS;
		return Math.clamp((samples.getLast().gameTime - samples.getFirst().gameTime) / seconds, 0, FULL_SPEED);
	}

	/** Seconds since the server last sent its time. */
	public double silence() {
		return lastHeard == 0 ? 0 : (System.nanoTime() - lastHeard) / NANOS;
	}

	private record Sample(long nanos, long gameTime) {
	}
}
