package dev.bloodlust.gui;

import dev.bloodlust.setting.Labeled;

public enum FontChoice implements Labeled {
	BLOODLUST("Bloodlust"),
	MINECRAFT("Minecraft"),
	PLAIN("Plain");

	private final String label;

	FontChoice(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}
}
