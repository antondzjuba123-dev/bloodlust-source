package dev.bloodlust.gui.render;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.setting.Labeled;

/** The accent colours to choose from. See {@link Theme#onAccent()} for the colour of text on top. */
public enum Palette implements Labeled {
	BLOODLUST("Bloodlust", 0xFFC73A48, 0xFFDC5A66),
	DUSK("Dusk", 0xFF9D6BFF, 0xFF3FE0E8),
	EMBER("Ember", 0xFFFF6B7D, 0xFFFFC15E),
	AURORA("Aurora", 0xFF38D6A6, 0xFFB7F064),
	ROSE("Rose", 0xFFFF7AB8, 0xFFBFA0FF),
	FROST("Frost", 0xFF6F9BFF, 0xFF9BE8FF),
	/** Whatever the player mixed on the Appearance page. */
	CUSTOM("Custom", 0, 0) {
		@Override
		public int at(float t) {
			return Bloodlust.appearance().ownColour(t);
		}
	};

	private final String label;
	private final int from;
	private final int to;

	Palette(String label, int from, int to) {
		this.label = label;
		this.from = from;
		this.to = to;
	}

	@Override
	public String label() {
		return label;
	}

	/** The colour at position {@code t}, from 0 to 1. */
	public int at(float t) {
		return Theme.mix(from, to, t);
	}
}
