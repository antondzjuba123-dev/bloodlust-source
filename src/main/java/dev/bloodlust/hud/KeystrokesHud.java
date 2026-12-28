package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.visuals.KeystrokesModule;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

/** The movement keys and mouse buttons, lit up while you press them. In the bottom right corner, above the gear panel. */
final class KeystrokesHud {
	private static final float MARGIN = 6;
	private static final float KEY = 20;
	private static final float GAP = 3;
	private static final float WIDTH = 3 * KEY + 2 * GAP;
	private static final float SPACE_HEIGHT = 10;
	private static final int LONGEST_NAME = 3;

	private final KeystrokesModule options;
	private final Key forward = new Key("W");
	private final Key left = new Key("A");
	private final Key back = new Key("S");
	private final Key right = new Key("D");
	private final Key attack = new Key("L");
	private final Key use = new Key("R");
	private final Key jump = new Key("");

	KeystrokesHud(KeystrokesModule options) {
		this.options = options;
	}

	/**
	 * @param below height that is already taken at the bottom of the screen
	 * @return how much is taken including this panel
	 */
	float render(Canvas canvas, Minecraft minecraft, float below, float seconds) {
		if (!options.isActive()) {
			return below;
		}

		Options keys = minecraft.options;
		float height = 2 * KEY + GAP + (options.mouse.get() ? KEY + GAP : 0) + (options.jump.get() ? SPACE_HEIGHT + GAP : 0);
		float y = KEY + GAP;
		canvas.begin(canvas.screenWidth() - MARGIN - WIDTH, canvas.screenHeight() - MARGIN - below - height);

		forward.draw(canvas, keys.keyUp, KEY + GAP, 0, KEY, KEY, seconds);
		left.draw(canvas, keys.keyLeft, 0, y, KEY, KEY, seconds);
		back.draw(canvas, keys.keyDown, KEY + GAP, y, KEY, KEY, seconds);
		right.draw(canvas, keys.keyRight, 2 * (KEY + GAP), y, KEY, KEY, seconds);
		y += KEY + GAP;

		if (options.mouse.get()) {
			float half = (WIDTH - GAP) / 2;
			attack.drawButton(canvas, keys.keyAttack, 0, y, half, options.clicks.get(), seconds);
			use.drawButton(canvas, keys.keyUse, half + GAP, y, half, options.clicks.get(), seconds);
			y += KEY + GAP;
		}

		if (options.jump.get()) {
			jump.draw(canvas, keys.keyJump, 0, y, WIDTH, SPACE_HEIGHT, seconds);
			jump.drawBar(canvas, y);
		}

		canvas.end();
		return below + MARGIN + height;
	}

	private static final class Key {
		private static final long SECOND = 1_000_000_000;

		private final String fallback;
		private final Smooth lit = new Smooth(0, 22);
		/** When this button was pressed, within the last second. */
		private final Deque<Long> presses = new ArrayDeque<>();
		private boolean wasDown;

		Key(String fallback) {
			this.fallback = fallback;
		}

		void draw(Canvas canvas, KeyMapping mapping, float x, float y, float width, float height, float seconds) {
			drawShape(canvas, mapping.isDown(), x, y, width, height, seconds);

			if (!fallback.isEmpty()) {
				canvas.textCentered(nameOf(mapping), x + width / 2, y + height / 2, TextStyle.STRONG, textColor());
			}
		}

		void drawButton(Canvas canvas, KeyMapping mapping, float x, float y, float width, boolean clicks, float seconds) {
			drawShape(canvas, mapping.isDown(), x, y, width, KEY, seconds);
			int perSecond = clicks ? countPresses(mapping.isDown()) : 0;
			float center = x + width / 2;

			if (clicks) {
				canvas.textCentered(fallback, center, y + 6.5F, TextStyle.SMALL_STRONG, textColor());
				canvas.textCentered(perSecond + " cps", center, y + 14.5F, TextStyle.SMALL, textColor());
			} else {
				canvas.textCentered(fallback, center, y + KEY / 2, TextStyle.STRONG, textColor());
			}
		}

		/** The line on the space bar. */
		void drawBar(Canvas canvas, float y) {
			canvas.roundRect(WIDTH / 2 - 10, y + SPACE_HEIGHT / 2 - 1, 20, 2, 1, textColor());
		}

		private void drawShape(Canvas canvas, boolean down, float x, float y, float width, float height, float seconds) {
			float t = lit.update(down ? 1 : 0, seconds);
			canvas.outlinedRoundRect(x, y, width, height, 5, Theme.HUD, Theme.HUD_OUTLINE);

			if (t > 0.01F) {
				float before = canvas.multiplyAlpha(t);
				canvas.accentRoundRect(x, y, width, height, 5, 0.1F, 0.9F);
				canvas.setAlpha(before);
			}
		}

		private int countPresses(boolean down) {
			long now = System.nanoTime();

			if (down && !wasDown) {
				presses.addLast(now);
			}

			wasDown = down;

			while (!presses.isEmpty() && now - presses.getFirst() > SECOND) {
				presses.removeFirst();
			}

			return presses.size();
		}

		private int textColor() {
			return Theme.mix(Theme.TEXT, Theme.onAccent(), lit.get());
		}

		/** Shows the key that is really bound, unless its name is too long to fit. */
		private String nameOf(KeyMapping mapping) {
			String name = mapping.getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT);
			return name.isEmpty() || name.length() > LONGEST_NAME ? fallback : name;
		}
	}
}
