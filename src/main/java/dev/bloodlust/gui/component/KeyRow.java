package dev.bloodlust.gui.component;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Module;

/** Shows which key switches a module, and lets the player change it. */
public final class KeyRow {
	static final float HEIGHT = 22;
	private static final float CAP_HEIGHT = 15;

	private final Module module;

	KeyRow(Module module) {
		this.module = module;
	}

	void draw(Ui ui, float x, float y, float width, boolean listening, Ui.PressHandler onPress) {
		Canvas canvas = ui.canvas;
		boolean bound = module.key() != Module.NO_KEY;
		String label = listening ? "Press a key" : bound ? nameOf(module.key()) : "Set key";
		float capWidth = capWidth(canvas, label);
		float capX = x + width - capWidth;
		float centerY = y + HEIGHT / 2;
		boolean hovered = ui.button(KeyCapture.controlId(module), capX, centerY - CAP_HEIGHT / 2, capWidth, CAP_HEIGHT, onPress);

		if (hovered) {
			ui.hint("Click and press a key, right-click to remove it");
		}

		canvas.text(module.usesHeldKey() ? "Hold to use" : "Key", x, centerY, TextStyle.SMALL, Theme.TEXT_MUTED);
		int text = listening ? Theme.highlight() : bound || hovered ? Theme.TEXT : Theme.TEXT_MUTED;
		drawCap(canvas, label, capX, centerY, hovered || listening ? Theme.CHIP_HOVER : Theme.CHIP, text);
	}

	static float capWidth(Canvas canvas, String label) {
		return Math.max(CAP_HEIGHT, canvas.textWidth(label, TextStyle.SMALL_STRONG) + 10);
	}

	static void drawCap(Canvas canvas, String label, float x, float centerY, int fill, int text) {
		float width = capWidth(canvas, label);
		canvas.roundRect(x, centerY - CAP_HEIGHT / 2, width, CAP_HEIGHT, 4, fill);
		canvas.textCentered(label, x + width / 2, centerY, TextStyle.SMALL_STRONG, text);
	}

	/** What the key is called on this keyboard. */
	public static String nameOf(int key) {
		return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
	}
}
