package dev.bloodlust.gui.render;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.FontChoice;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;

/**
 * Remembers text that was put in reading order and measured. Both are slow, and most of what is on the screen says the
 * same as in the frame before.
 */
final class TextCache {
	private static final int VANILLA_FONT_SIZE = 10;
	private static final int MAX_ENTRIES = 4000;
	/** A resource pack can bring other fonts at any time, so nothing is remembered for long. */
	private static final long LIFETIME = 10_000;

	private static final Map<String, Style> FONT_STYLES = new HashMap<>();
	private static final Style PLAIN_FONT =
			Style.EMPTY.withFont(new FontDescription.Resource(Identifier.withDefaultNamespace("uniform")));

	private static final Map<Key, Line> LINES = new HashMap<>();
	private static final Map<FitKey, String> FITTED = new HashMap<>();
	private static long expires;

	private TextCache() {
	}

	/** Called once for every canvas, so before each frame. */
	static void clean() {
		long now = Util.getMillis();

		if (now >= expires || LINES.size() > MAX_ENTRIES || FITTED.size() > MAX_ENTRIES) {
			LINES.clear();
			FITTED.clear();
			expires = now + LIFETIME;
		}
	}

	/** @param size height of the font in screen pixels */
	static Line line(Font font, String text, TextStyle style, int size) {
		Key key = new Key(text, style, size, Bloodlust.appearance().font.get());
		Line line = LINES.get(key);

		if (line == null) {
			line = lay(font, key);
			LINES.put(key, line);
		}

		return line;
	}

	/** Shortens text with an ellipsis until it is at most {@code maxWidth} screen pixels wide. */
	static String fit(Font font, String text, TextStyle style, int size, float maxWidth) {
		if (line(font, text, style, size).width() <= maxWidth) {
			return text;
		}

		FitKey key = new FitKey(new Key(text, style, size, Bloodlust.appearance().font.get()), maxWidth);
		String fitted = FITTED.get(key);

		if (fitted == null) {
			fitted = shorten(font, key);
			FITTED.put(key, fitted);
		}

		return fitted;
	}

	private static String shorten(Font font, FitKey key) {
		Key whole = key.text;
		int length = whole.text.length();

		while (length > 0 && lay(font, whole.with(whole.text.substring(0, length) + "\u2026")).width() > key.maxWidth) {
			length--;
		}

		return whole.text.substring(0, length).stripTrailing() + "\u2026";
	}

	private static Line lay(Font font, Key key) {
		boolean ownFont = key.font == FontChoice.BLOODLUST && isCovered(key.text);
		Style style = ownFont ? fontStyle(key.style.face, key.size) : key.font == FontChoice.PLAIN ? PLAIN_FONT : Style.EMPTY;
		FormattedCharSequence characters = Component.literal(key.text).withStyle(style).getVisualOrderText();
		float stretch = ownFont ? 1 : (float) key.size / VANILLA_FONT_SIZE;
		return new Line(characters, font.width(characters) * stretch, stretch);
	}

	/** One of the fonts in assets/bloodlust/font. */
	static Style fontStyle(String face, int size) {
		return FONT_STYLES.computeIfAbsent(face + "_" + size,
				name -> Style.EMPTY.withFont(new FontDescription.Resource(Bloodlust.id(name))));
	}

	/** The bundled font has Latin, Greek and Cyrillic. Anything else, such as a Japanese mob name, uses the game's. */
	private static boolean isCovered(String text) {
		return text.codePoints().allMatch(c -> c >= 0x20 && c <= 0x17F || c >= 0x370 && c <= 0x4FF
				|| c >= 0x2010 && c <= 0x203A);
	}

	/**
	 * Text that is ready to be drawn.
	 *
	 * @param width in screen pixels
	 * @param stretch how much the font has to be enlarged, as the game's own comes in one size only
	 */
	record Line(FormattedCharSequence characters, float width, float stretch) {
	}

	private record Key(String text, TextStyle style, int size, FontChoice font) {
		Key with(String otherText) {
			return new Key(otherText, style, size, font);
		}
	}

	private record FitKey(Key text, float maxWidth) {
	}
}
