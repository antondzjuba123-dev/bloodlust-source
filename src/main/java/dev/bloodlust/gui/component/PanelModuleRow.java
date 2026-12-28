package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Module;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * One module in a category panel: a single line that lights up while the module is on. A left click switches it, a right
 * click (or the dots) unfolds its settings and key underneath.
 */
public final class PanelModuleRow {
	static final float HEIGHT = 18;
	private static final float TEXT_LEFT = 8;
	private static final float MENU_ZONE = 16;
	private static final float INSET = 7;
	private static final float RADIUS = 4;

	/** Which rows were unfolded when the menu was last used, so that they are still open the next time. */
	private static final Set<String> OPENED = new HashSet<>();

	private final Module module;
	private final List<SettingRow> rows;
	private final KeyRow keyRow;
	private final Smooth open;
	private final Smooth hover = new Smooth(0, 18);
	private final Smooth lit;
	private boolean opened;

	public PanelModuleRow(Module module) {
		this.module = module;
		this.rows = SettingRow.createAll(module.id(), module.settings());
		this.keyRow = new KeyRow(module);
		this.lit = new Smooth(module.isEnabled() ? 1 : 0, 16);
		this.opened = OPENED.contains(module.id());
		this.open = new Smooth(opened ? 1 : 0, 15);
	}

	public boolean isOpened() {
		return opened;
	}

	public void setOpened(boolean opened) {
		this.opened = opened;

		if (opened) {
			OPENED.add(module.id());
		} else {
			OPENED.remove(module.id());
		}
	}

	/** Height it was drawn with last, or will be drawn with next. */
	public float height(Canvas canvas, float width) {
		return HEIGHT + open.get() * settingsHeight(canvas, width - 2 * INSET);
	}

	private float settingsHeight(Canvas canvas, float width) {
		return rows.stream().filter(SettingRow::isShown).map(row -> row.height(canvas, width)).reduce(0F, Float::sum)
				+ KeyRow.HEIGHT + 10;
	}

	/**
	 * @param showCategory whether to name the category on the right, for lists that mix categories
	 * @param listeningForKey whether the next key press will be bound to this module
	 * @param onKeyCap called when the user wants to bind a key, or with the right button to clear it
	 */
	public void draw(Ui ui, float x, float y, float width, boolean showCategory, boolean listeningForKey,
			Ui.PressHandler onKeyCap) {
		Canvas canvas = ui.canvas;
		open.update(opened ? 1 : 0, ui.seconds);
		float height = height(canvas, width);
		float t = lit.update(module.isEnabled() ? 1 : 0, ui.seconds);

		boolean hovered = ui.button(module.id() + ":card", x, y, width, HEIGHT, button -> {
			if (button == Ui.RIGHT_BUTTON) {
				setOpened(!opened);
			} else {
				module.setEnabled(!module.isEnabled());
			}
		});
		boolean overMenu = ui.button(module.id() + ":settings", x + width - MENU_ZONE, y, MENU_ZONE, HEIGHT,
				button -> setOpened(!opened));
		float h = hover.update(hovered ? 1 : 0, ui.seconds);

		if (hovered) {
			ui.hint(module.description() + " \u00B7 Left-click to switch it, right-click for its settings");
		}

		drawLine(canvas, x, y, width, t, h);
		float centerY = y + HEIGHT / 2;
		float textRight = x + width - MENU_ZONE;

		if (showCategory) {
			String category = module.category().label();
			canvas.textRight(category, textRight, centerY, TextStyle.SMALL, Theme.TEXT_MUTED);
			textRight -= canvas.textWidth(category, TextStyle.SMALL) + 6;
		}

		TextStyle style = t > 0.5F ? TextStyle.STRONG : TextStyle.BODY;
		int color = Theme.mix(Theme.mix(Theme.TEXT_MUTED, Theme.TEXT, 0.25F + 0.55F * h), Theme.TEXT, t);
		canvas.text(canvas.fit(module.name(), style, textRight - x - TEXT_LEFT), x + TEXT_LEFT, centerY, style, color);

		drawDots(canvas, x + width - MENU_ZONE / 2, centerY, Theme.fade(color, overMenu || opened ? 1 : 0.35F + 0.3F * h));

		if (open.get() > 0.01F) {
			ui.clip(x, y + HEIGHT, width, height - HEIGHT);
			canvas.roundRect(x, y + HEIGHT + 1, width, height - HEIGHT - 3, RADIUS, Theme.SIDEBAR);
			drawSettings(ui, x + INSET, y + HEIGHT + 5, width - 2 * INSET, listeningForKey, onKeyCap);
			ui.unclip();
		}
	}

	/** Raised, with a thin mark in the accent colour, while the module is on. A little lighter under the mouse. */
	private static void drawLine(Canvas canvas, float x, float y, float width, float lit, float hover) {
		if (lit > 0.01F) {
			canvas.roundRect(x, y + 0.5F, width, HEIGHT - 1, RADIUS, Theme.fade(Theme.TILE, lit));
			canvas.roundRect(x + 1.5F, y + 4.5F, 2, HEIGHT - 9, 1, Theme.fade(Theme.primary(), lit));
		}

		if (hover > 0.01F) {
			canvas.roundRect(x, y + 0.5F, width, HEIGHT - 1, RADIUS, Theme.fade(Theme.CHIP, hover));
		}
	}

	/** Three small dots, the usual sign that there is more behind something. */
	private static void drawDots(Canvas canvas, float centerX, float centerY, int color) {
		for (int i = -1; i <= 1; i++) {
			canvas.circle(centerX, centerY + 3 * i, 0.75F, color);
		}
	}

	private void drawSettings(Ui ui, float x, float y, float width, boolean listening, Ui.PressHandler onKeyCap) {
		float rowY = y;

		for (SettingRow row : rows) {
			if (row.isShown()) {
				row.draw(ui, x, rowY, width);
				rowY += row.height(ui.canvas, width);
			}
		}

		keyRow.draw(ui, x, rowY, width, listening, onKeyCap);
	}
}
