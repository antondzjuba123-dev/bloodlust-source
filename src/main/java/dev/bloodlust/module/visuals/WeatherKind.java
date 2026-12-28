package dev.bloodlust.module.visuals;

import dev.bloodlust.setting.Labeled;

public enum WeatherKind implements Labeled {
	CLEAR("Clear"),
	RAIN("Rain"),
	SNOW("Snow");

	private final String label;

	WeatherKind(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}
}
