package dev.bloodlust.gui.render;

import dev.bloodlust.Bloodlust;
import net.minecraft.util.Mth;

/** Every colour the interface uses, as ARGB. The accent depends on the palette the player picked. */
public final class Theme {
	public static final int WARNING = 0xFFFFB454;
	public static final int DANGER = 0xFFFF6B81;
	public static final int GOOD = 0xFF7BE495;

	/** Behind the menu. The player chooses how much of it there is. */
	public static final int BACKDROP = 0xFF050506;
	public static final int SHADOW = 0xB0000000;
	public static final int WINDOW = 0xFF121215;
	/** Slightly see-through, for panels that stay on screen while playing. */
	public static final int HUD = 0xCC111114;
	public static final int HUD_OUTLINE = 0x1FFFFFFF;
	public static final int SIDEBAR = 0xFF0C0C0E;
	public static final int OUTLINE = 0xFF27272D;
	public static final int OUTLINE_HOVER = 0xFF3C3C45;
	public static final int DIVIDER = 0x14FFFFFF;
	public static final int FIELD = 0xFF1A1A1F;
	public static final int CARD = 0xFF18181C;
	public static final int CARD_HOVER = 0xFF1F1F25;
	public static final int TILE = 0xFF26262C;
	// See-through, so these stand out just as well on a card that is lit up in the accent colour.
	public static final int CONTROL = 0x24FFFFFF;
	public static final int CHIP = 0x12FFFFFF;
	public static final int CHIP_HOVER = 0x22FFFFFF;

	public static final int TEXT = 0xFFF3F3F6;
	public static final int TEXT_MUTED = 0xFF9C9CA8;
	public static final int TEXT_ON_ACCENT = 0xFF101013;

	/** How light the player's own colours are. Dark text has to stay readable on every one of them. */
	private static final float LIGHTNESS = 0.72F;

	private Theme() {
	}

	/** The accent gradient at position {@code t}, from 0 to 1. */
	public static int accent(float t) {
		return Bloodlust.appearance().palette.get().at(t);
	}

	/** The start of the accent gradient, for filled controls. */
	public static int primary() {
		return accent(0);
	}

	/** Text and icons on top of the accent: white where that can be read, dark on the lighter palettes. */
	public static int onAccent() {
		int color = accent(0.3F);
		double luminance = 0.2126 * linear(color >>> 16) + 0.7152 * linear(color >>> 8) + 0.0722 * linear(color);
		return luminance < 0.3 ? 0xFFFFFFFF : TEXT_ON_ACCENT;
	}

	private static double linear(int channel) {
		return Math.pow((channel & 0xFF) / 255.0, 2.2);
	}

	/** The bright end of the accent gradient, for small things that have to stand out. */
	public static int highlight() {
		return accent(1);
	}

	/**
	 * A colour that dark text can be read on.
	 *
	 * @param hue position on the colour wheel, from 0 to 1
	 * @param strength from 0 for grey to 1 for as colourful as possible
	 */
	public static int light(float hue, float strength) {
		float value = LIGHTNESS + (1 - LIGHTNESS) * strength;
		return 0xFF000000 | Mth.hsvToRgb(hue % 1, 2 * (1 - LIGHTNESS / value), value);
	}

	/** From red through yellow to green. */
	public static int condition(float share) {
		return share < 0.5F ? mix(DANGER, WARNING, share * 2) : mix(WARNING, GOOD, share * 2 - 1);
	}

	public static int mix(int from, int to, float t) {
		float amount = Math.clamp(t, 0.0F, 1.0F);
		int result = 0;

		for (int shift = 0; shift < 32; shift += 8) {
			int a = from >>> shift & 0xFF;
			int b = to >>> shift & 0xFF;
			result |= Math.round(a + (b - a) * amount) << shift;
		}

		return result;
	}

	public static int fade(int color, float alpha) {
		int faded = Math.round((color >>> 24) * Math.clamp(alpha, 0.0F, 1.0F));
		return faded << 24 | color & 0xFFFFFF;
	}
}
