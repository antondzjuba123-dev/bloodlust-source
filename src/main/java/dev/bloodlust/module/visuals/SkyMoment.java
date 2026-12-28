package dev.bloodlust.module.visuals;

import dev.bloodlust.setting.Labeled;

/** The times of day Sky Time can hold the sky at, in ticks since sunrise. */
public enum SkyMoment implements Labeled {
	MORNING("Morning", 1000),
	NOON("Noon", 6000),
	SUNSET("Sunset", 12500),
	MIDNIGHT("Midnight", 18000);

	private final String label;
	final int ticks;

	SkyMoment(String label, int ticks) {
		this.label = label;
		this.ticks = ticks;
	}

	@Override
	public String label() {
		return label;
	}
}
