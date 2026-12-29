package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.Setting;
import java.util.List;

/** Everything about one module on a page of its own: what it does, its switch, its key and all of its settings. */
public final class ModulePage {
	private static final float BANNER = 48;
	private static final float TILE = 32;
	private static final float RADIUS = 7;
	private static final float PADDING = 12;
	private static final float GAP = 8;
	private static final float HEADING = 16;
	private static final float ROW_GAP = 9;
	private static final float SWITCH_WIDTH = 28;

	private final Module module;
	private final KeyCapture keys;
	private final List<SettingRow> rows;
	private final KeyRow keyRow;
	private final ToggleSwitch toggle;
	private final ScrollArea scroll = new ScrollArea();

	public ModulePage(Module module, KeyCapture keys) {
		this.module = module;
		this.keys = keys;
		this.rows = SettingRow.createAll(module.id(), module.settings());
		this.keyRow = new KeyRow(module);
		this.toggle = new ToggleSwitch(SWITCH_WIDTH, 15, module.isEnabled());
	}

	public Module module() {
		return module;
	}

	public void scroll(double notches) {
		scroll.scroll(notches);
	}

	public void draw(Ui ui, float x, float y, float width, float height) {
		float top = scroll.begin(ui, x, y, width, height);
		drawBanner(ui, x, top, width);
		float bottom = top + BANNER + GAP;
		bottom = drawKey(ui, x, bottom, width);
		bottom = drawSettings(ui, x, bottom + GAP, width);
		scroll.end(ui, bottom - top);
	}

	private void drawBanner(Ui ui, float x, float y, float width) {
		Canvas canvas = ui.canvas;
		float centerY = y + BANNER / 2;
		canvas.outlinedRoundRect(x, y, width, BANNER, RADIUS, Theme.CARD, Theme.OUTLINE);
		canvas.roundRect(x + 8, centerY - TILE / 2, TILE, TILE, 6, Theme.TILE);
		canvas.icon(module.icon(), x + 8 + TILE / 2, centerY, 20, Theme.TEXT);

		float switchX = x + width - PADDING - SWITCH_WIDTH;
		ui.button(module.id() + ":toggle", switchX - 32, y + 8, SWITCH_WIDTH + 32 + PADDING, BANNER - 16,
				button -> module.setEnabled(!module.isEnabled()));
		toggle.draw(ui, switchX, centerY, module.isEnabled());
		canvas.textRight(module.isEnabled() ? "On" : "Off", switchX - 8, centerY, TextStyle.SMALL_STRONG,
				module.isEnabled() ? Theme.TEXT : Theme.TEXT_MUTED);

		float left = x + 8 + TILE + 10;
		float room = switchX - 38 - left;
		canvas.text(canvas.fit(module.description(), TextStyle.STRONG, room), left, centerY - 6.5F, TextStyle.STRONG, Theme.TEXT);
		String names = module.aliases().isEmpty() ? "" : " \u00B7 Also known as " + String.join(", ", module.aliases());
		canvas.text(canvas.fit(module.category().label() + names, TextStyle.SMALL, room), left, centerY + 7.5F, TextStyle.SMALL,
				Theme.TEXT_MUTED);
	}

	private float drawKey(Ui ui, float x, float y, float width) {
		float height = KeyRow.HEIGHT + 8;
		ui.canvas.outlinedRoundRect(x, y, width, height, RADIUS, Theme.CARD, Theme.OUTLINE);
		keyRow.draw(ui, x + PADDING, y + 4, width - 2 * PADDING, keys.isWaiting(module), button -> keys.press(module, button));
		return y + height;
	}

	/** Returns where the settings end. */
	private float drawSettings(Ui ui, float x, float y, float width) {
		Canvas canvas = ui.canvas;
		List<SettingRow> shown = rows.stream().filter(SettingRow::isShown).toList();
		canvas.text(shown.isEmpty() ? "This module has no settings" : "Settings", x, y + 6, TextStyle.SMALL_STRONG, Theme.TEXT_MUTED);
		float top = y + HEADING;

		if (shown.isEmpty()) {
			return top;
		}

		float inner = width - 2 * PADDING;
		float height = 2 * PADDING - ROW_GAP;

		for (SettingRow row : shown) {
			height += row.height(canvas, inner) + ROW_GAP;
		}

		canvas.outlinedRoundRect(x, top, width, height, RADIUS, Theme.CARD, Theme.OUTLINE);
		float rowY = top + PADDING;

		for (int i = 0; i < shown.size(); i++) {
			if (i > 0) {
				canvas.rect(x + PADDING, rowY - ROW_GAP / 2 - 0.5F, inner, 0.5F, Theme.OUTLINE);
			}

			shown.get(i).draw(ui, x + PADDING, rowY, inner);
			rowY += shown.get(i).height(canvas, inner) + ROW_GAP;
		}

		return top + height;
	}

	/**
	 * The way back, the module's name, and the buttons on the right.
	 *
	 * @param from what the page is called that the way back leads to
	 */
	public void drawHeader(Ui ui, float x, float centerY, float width, String from, Runnable onBack) {
		Canvas canvas = ui.canvas;
		Buttons.icon(ui, "page:back", Icon.BACK, x + 9, centerY, Theme.TEXT_MUTED, "Back to " + from, onBack);
		float right = x + width;

		if (!module.settings().isEmpty()) {
			right -= Buttons.textWidth(canvas, "Reset");
			Buttons.text(ui, "page:reset", "Reset", right, centerY - 9, 18, () -> module.settings().forEach(Setting::reset));
			right -= 6;
		}

		Buttons.favourite(ui, module, right - 11, centerY);
		canvas.text(canvas.fit(module.name(), TextStyle.TITLE, right - 28 - x - 26), x + 26, centerY, TextStyle.TITLE, Theme.TEXT);
	}
}
