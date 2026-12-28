package dev.bloodlust.module.world;

import dev.bloodlust.setting.Labeled;

/** What Vein Miner takes down as a whole. */
public enum VeinKind implements Labeled {
	ORES("Ores"),
	TREES("Tree trunks");

	private final String label;

	VeinKind(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}
}
