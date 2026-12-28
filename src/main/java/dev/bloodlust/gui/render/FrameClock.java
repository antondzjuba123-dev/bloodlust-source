package dev.bloodlust.gui.render;

import net.minecraft.util.Util;

/** Measures the time between frames, for animations. */
public final class FrameClock {
	private static final float NANOS_PER_SECOND = 1.0E9F;
	/** After a pause or a hitch, animations carry on from where they were instead of jumping to the end. */
	private static final float LONGEST_FRAME = 0.1F;

	private long last;

	/** Seconds since the last call. */
	public float next() {
		long now = Util.getNanos();
		float seconds = last == 0 ? 0 : Math.min((now - last) / NANOS_PER_SECOND, LONGEST_FRAME);
		last = now;
		return seconds;
	}
}
