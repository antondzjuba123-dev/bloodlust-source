package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;

/** Plain buttons that keep no state of their own. */
public final class Buttons {
	private static final float ICON_BUTTON = 22;

	private Buttons() {
	}

	public static float textWidth(Canvas canvas, String label) {
		return canvas.textWidth(label, TextStyle.SMALL_STRONG) + 20;
	}

	/** A quiet button with a label. */
	public static void text(Ui ui, String id, String label, float x, float y, float height, Runnable action) {
		float width = textWidth(ui.canvas, label);
		boolean hovered = ui.button(id, x, y, width, height, button -> action.run());
		ui.canvas.roundRect(x, y, width, height, 5, hovered ? Theme.CHIP_HOVER : Theme.CHIP);
		ui.canvas.textCentered(label, x + width / 2, y + height / 2, TextStyle.SMALL_STRONG, Theme.TEXT);
	}

	/** The button for the main thing to do on a page. */
	public static void accent(Ui ui, String id, Icon icon, String label, float x, float y, float width, float height,
			Runnable action) {
		Canvas canvas = ui.canvas;
		boolean hovered = ui.button(id, x, y, width, height, button -> action.run());
		canvas.accentRoundRect(x, y, width, height, 5, hovered ? 0.25F : 0, 1);
		float content = 14 + canvas.textWidth(label, TextStyle.STRONG);
		float left = x + (width - content) / 2;
		canvas.icon(icon, left + 5, y + height / 2, 10, Theme.onAccent());
		canvas.text(label, left + 14, y + height / 2, TextStyle.STRONG, Theme.onAccent());
	}

	/** A square button with only an icon. The hint says what it does. */
	public static void icon(Ui ui, String id, Icon icon, float centerX, float centerY, int color, String hint,
			Runnable action) {
		float half = ICON_BUTTON / 2;
		boolean hovered = ui.button(id, centerX - half, centerY - half, ICON_BUTTON, ICON_BUTTON, button -> action.run());

		if (hovered) {
			ui.hint(hint);
			ui.canvas.roundRect(centerX - half, centerY - half, ICON_BUTTON, ICON_BUTTON, 6, Theme.CHIP_HOVER);
		}

		ui.canvas.icon(icon, centerX, centerY, 10, hovered ? Theme.TEXT : color);
	}
}
