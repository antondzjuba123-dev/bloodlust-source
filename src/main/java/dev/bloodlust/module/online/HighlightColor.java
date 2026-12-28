package dev.bloodlust.module.online;

import dev.bloodlust.setting.Labeled;

/** Colours for words that should catch your eye in the chat. */
public enum HighlightColor implements Labeled {
	GOLD("Gold", 0xFFAA00),
	YELLOW("Yellow", 0xFFFF55),
	GREEN("Green", 0x55FF55),
	AQUA("Aqua", 0x55FFFF),
	PINK("Pink", 0xFF55FF),
	RED("Red", 0xFF5555);

	private final String label;
	private final int rgb;

	HighlightColor(String label, int rgb) {
		this.label = label;
		this.rgb = rgb;
	}

	@Override
	public String label() {
		return label;
	}

	int rgb() {
		return rgb;
	}
}
