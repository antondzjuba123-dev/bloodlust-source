package dev.bloodlust.module.visuals;

import dev.bloodlust.setting.Labeled;

public enum SpeedUnit implements Labeled {
	BLOCKS_PER_SECOND("Blocks per second", "blocks/s", 1),
	KILOMETRES_PER_HOUR("Kilometres per hour", "km/h", 3.6F);

	private final String label;
	private final String suffix;
	private final float factor;

	SpeedUnit(String label, String suffix, float factor) {
		this.label = label;
		this.suffix = suffix;
		this.factor = factor;
	}

	@Override
	public String label() {
		return label;
	}

	public String suffix() {
		return suffix;
	}

	/** Turns a speed in blocks per second into this unit. */
	public float convert(float blocksPerSecond) {
		return blocksPerSecond * factor;
	}
}
