package dev.bloodlust.gui;

import dev.bloodlust.setting.Labeled;

public enum InterfaceSize implements Labeled {
	SMALL("Small", 0.8F),
	NORMAL("Normal", 1),
	LARGE("Large", 1.25F);

	private final String label;
	private final float factor;

	InterfaceSize(String label, float factor) {
		this.label = label;
		this.factor = factor;
	}

	@Override
	public String label() {
		return label;
	}

	public float factor() {
		return factor;
	}
}
