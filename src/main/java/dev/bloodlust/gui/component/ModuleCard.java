package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Module;

/**
 * One module as a tile: a big icon with the name under it, and a bar along the bottom that says whether it is on. A left
 * click switches it, a right click or the gear opens its settings.
 */
final class ModuleCard {
	static final float HEIGHT = 92;
	private static final float RADIUS = 7;
	private static final float BAR = 22;
	private static final int ICON = 20;
	private static final float SWITCH_WIDTH = 22;
	private static final float SIDE = 8;
	/** A key with a long name, such as "Right Shift", would run into the icon. */
	private static final float MAX_CAP_WIDTH = 30;

	private final Module module;
	private final ToggleSwitch toggle;
	private final Smooth hover = new Smooth(0, 16);
	private final Smooth lit;

	ModuleCard(Module module) {
		this.module = module;
		this.toggle = new ToggleSwitch(SWITCH_WIDTH, 12, module.isEnabled());
		this.lit = new Smooth(module.isEnabled() ? 1 : 0, 14);
	}

	/**
	 * @param showCategory whether to name the category instead of describing the module, for lists that mix categories
	 * @param onOpen opens the page with the module's settings
	 */
	void draw(Ui ui, float x, float y, float width, boolean showCategory, Runnable onOpen) {
		Canvas canvas = ui.canvas;
		float t = lit.update(module.isEnabled() ? 1 : 0, ui.seconds);
		boolean hovered = ui.button(module.id() + ":card", x, y, width, HEIGHT, button -> {
			if (button == Ui.RIGHT_BUTTON) {
				onOpen.run();
			} else {
				module.setEnabled(!module.isEnabled());
			}
		});
		float h = hover.update(hovered ? 1 : 0, ui.seconds);

		if (hovered) {
			ui.hint(module.description() + " \u00B7 Click to switch it, right-click for its settings");
		}

		int fill = Theme.mix(Theme.CARD, Theme.CARD_HOVER, h);
		int outline = Theme.mix(Theme.mix(Theme.OUTLINE, Theme.OUTLINE_HOVER, h), Theme.primary(), 0.55F * t);
		canvas.outlinedRoundRect(x, y, width, HEIGHT, RADIUS, fill, outline);

		float centerX = x + width / 2;
		float textWidth = width - 2 * SIDE;
		canvas.icon(module.icon(), centerX, y + 25, ICON, Theme.mix(Theme.mix(Theme.TEXT_MUTED, Theme.TEXT, 0.4F * h), Theme.TEXT, t));
		canvas.textCentered(canvas.fit(module.name(), TextStyle.STRONG, textWidth), centerX, y + 46, TextStyle.STRONG, Theme.TEXT);
		String line = showCategory ? module.category().label() : module.description();
		canvas.textCentered(canvas.fit(line, TextStyle.SMALL, textWidth), centerX, y + 58.5F, TextStyle.SMALL, Theme.TEXT_MUTED);

		drawCorners(ui, x, y, width, hovered);
		drawBar(ui, x, y + HEIGHT - BAR, width, t, onOpen);
	}

	/** The key in the top left corner, the star in the top right one. */
	private void drawCorners(Ui ui, float x, float y, float width, boolean hovered) {
		if (module.key() != Module.NO_KEY) {
			String key = KeyRow.nameOf(module.key());

			if (KeyRow.capWidth(ui.canvas, key) <= MAX_CAP_WIDTH) {
				KeyRow.drawCap(ui.canvas, key, x + 6, y + 13.5F, Theme.CHIP, Theme.TEXT_MUTED);
			}
		}

		if (hovered || module.isFavourite()) {
			Buttons.favourite(ui, module, x + width - 14, y + 14);
		}
	}

	private void drawBar(Ui ui, float x, float y, float width, float lit, Runnable onOpen) {
		Canvas canvas = ui.canvas;
		float centerY = y + BAR / 2 - 0.5F;
		canvas.rect(x + 1, y, width - 2, 0.5F, Theme.OUTLINE);

		boolean overGear = ui.button(module.id() + ":settings", x, y, BAR + 4, BAR, button -> onOpen.run());

		if (overGear) {
			ui.hint("Settings of " + module.name());
			canvas.roundRect(x + 4, y + 2.5F, BAR - 4, BAR - 6, 4, Theme.CHIP_HOVER);
		}

		canvas.icon(Icon.SETTINGS, x + 4 + (BAR - 4) / 2, centerY, 10, overGear ? Theme.TEXT : Theme.TEXT_MUTED);

		float switchX = x + width - SIDE - SWITCH_WIDTH;
		ui.button(module.id() + ":toggle", switchX - 5, y, SWITCH_WIDTH + 5 + SIDE, BAR,
				button -> module.setEnabled(!module.isEnabled()));
		canvas.text(module.isEnabled() ? "On" : "Off", x + BAR + 6, centerY, TextStyle.SMALL_STRONG,
				Theme.mix(Theme.TEXT_MUTED, Theme.TEXT, lit));
		toggle.draw(ui, switchX, centerY, module.isEnabled());
	}
}
