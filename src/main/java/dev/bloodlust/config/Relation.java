package dev.bloodlust.config;

import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.setting.Labeled;

/** What somebody is to you. Friends are never attacked, targets are attacked first. */
public enum Relation implements Labeled {
	FRIEND("Friend", Theme.GOOD),
	TARGET("Target", Theme.DANGER);

	private final String label;
	private final int color;

	Relation(String label, int color) {
		this.label = label;
		this.color = color;
	}

	@Override
	public String label() {
		return label;
	}

	/** The colour for their name, their outline and their dot on the radar, as ARGB. */
	public int color() {
		return color;
	}
}
