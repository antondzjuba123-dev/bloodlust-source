package dev.bloodlust.module.visuals;

import dev.bloodlust.setting.Labeled;

/** Things that get in the way of seeing, which Clear View can leave out. */
public enum Clutter implements Labeled {
	RAIN("Rain"),
	FOG("Fog"),
	FIRE("Fire"),
	OVERLAYS("Pumpkin and snow"),
	SHAKE("Hurt shake"),
	BLINDNESS("Blindness"),
	NAUSEA("Nausea"),
	PARTICLES("Particles"),
	TOTEM("Totem effect"),
	BOSS_BARS("Boss bars"),
	SCOREBOARD("Scoreboard");

	private final String label;

	Clutter(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}
}
