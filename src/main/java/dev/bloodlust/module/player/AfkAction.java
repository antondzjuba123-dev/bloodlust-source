package dev.bloodlust.module.player;

import dev.bloodlust.setting.Labeled;

/** The small signs of life Anti AFK can give. */
public enum AfkAction implements Labeled {
	JUMP("Jump"),
	TURN("Turn"),
	SWING("Swing");

	private final String label;

	AfkAction(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}
}
