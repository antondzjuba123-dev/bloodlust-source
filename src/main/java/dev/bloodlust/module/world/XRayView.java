package dev.bloodlust.module.world;

import dev.bloodlust.setting.Labeled;

/** What X-Ray does with everything around the ores. */
public enum XRayView implements Labeled {
	ONLY_ORES("Only ores"),
	NORMAL_WORLD("Normal world");

	private final String label;

	XRayView(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}
}
