package dev.bloodlust.module;

import dev.bloodlust.gui.render.Icon;

public enum Category {
	COMBAT("Combat", Icon.COMBAT),
	MOVEMENT("Movement", Icon.MOVEMENT),
	PLAYER("Player", Icon.PLAYER),
	WORLD("World", Icon.WORLD),
	VISUALS("Visuals", Icon.VISUALS),
	ONLINE("Online", Icon.ONLINE);

	private final String label;
	private final Icon icon;

	Category(String label, Icon icon) {
		this.label = label;
		this.icon = icon;
	}

	public String label() {
		return label;
	}

	public Icon icon() {
		return icon;
	}
}
