package dev.bloodlust.gui.render;

/** A number that glides towards its goal at a speed that does not depend on the frame rate. */
public final class Smooth {
	private final float speed;
	private float value;

	/** @param speed higher is faster; 14 settles in roughly a fifth of a second */
	public Smooth(float start, float speed) {
		this.value = start;
		this.speed = speed;
	}

	public float update(float goal, float seconds) {
		value += (goal - value) * (1.0F - (float) Math.exp(-speed * seconds));

		if (Math.abs(goal - value) < 0.001F) {
			value = goal;
		}

		return value;
	}

	public float get() {
		return value;
	}

	public void snap(float value) {
		this.value = value;
	}
}
