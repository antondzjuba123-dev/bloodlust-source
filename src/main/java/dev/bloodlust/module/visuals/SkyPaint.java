package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.setting.Labeled;

/** Colours for the sky and its horizon. */
public enum SkyPaint implements Labeled {
	ACCENT("Accent", 0, 0),
	SUNSET("Sunset", 0xFFE8694A, 0xFFFFC07A),
	VIOLET("Violet", 0xFF6A4BD8, 0xFFB39BFF),
	CRIMSON("Crimson", 0xFF7A1A34, 0xFFD9596B),
	MINT("Mint", 0xFF3FBF9A, 0xFFB7F0D8),
	MIDNIGHT("Midnight", 0xFF0B1030, 0xFF1C2550);

	private final String label;
	private final int sky;
	private final int horizon;

	SkyPaint(String label, int sky, int horizon) {
		this.label = label;
		this.sky = sky;
		this.horizon = horizon;
	}

	@Override
	public String label() {
		return label;
	}

	int sky() {
		return this == ACCENT ? Theme.primary() : sky;
	}

	int horizon() {
		return this == ACCENT ? Theme.highlight() : horizon;
	}
}
