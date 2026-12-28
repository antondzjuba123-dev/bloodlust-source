package dev.bloodlust.module.player;

import dev.bloodlust.setting.Labeled;

/** The nine hotbar slots, named after the number keys. */
public enum HotbarSlot implements Labeled {
	ONE("1"),
	TWO("2"),
	THREE("3"),
	FOUR("4"),
	FIVE("5"),
	SIX("6"),
	SEVEN("7"),
	EIGHT("8"),
	NINE("9");

	private final String label;

	HotbarSlot(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}
}
