package dev.bloodlust.module.visuals;

import dev.bloodlust.setting.Labeled;
import org.jspecify.annotations.Nullable;

/** What supporters of the highest tier can wear on their head. {@link HeadpieceLayer} draws it. */
public enum Headpiece implements Labeled {
	CROWN("Crown"),
	HALO("Halo"),
	HORNS("Horns"),
	NOTHING("Nothing");

	private final String label;

	Headpiece(String label) {
		this.label = label;
	}

	public static @Nullable Headpiece named(String name) {
		for (Headpiece headpiece : values()) {
			if (headpiece.label.equalsIgnoreCase(name)) {
				return headpiece;
			}
		}

		return null;
	}

	@Override
	public String label() {
		return label;
	}
}
