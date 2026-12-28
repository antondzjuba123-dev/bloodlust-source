package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Module;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** One module: icon, name and switch on top, settings and key underneath when opened. Lit up while it is on. */
public final class ModuleCard {
	private static final float HEADER = 40;
	private static final float RADIUS = 7;
	private static final float PADDING = 10;
	private static final float TILE = 24;
	private static final float TEXT_LEFT = 8 + TILE + 8;
	private static final float SWITCH_WIDTH = 24;
	/** A key with a long name, such as "Right Shift", would push the module's own name away. */
	private static final float MAX_CAP_WIDTH = 34;

	/** Which cards were open when the menu was last used, so that they are still open the next time. */
	private static final Set<String> OPENED = new HashSet<>();

	private final Module module;
	private final List<SettingRow> rows;
	private final KeyRow keyRow;
	private final ToggleSwitch toggle;
	private final Smooth open;
	private final Smooth hover = new Smooth(0, 16);
	private final Smooth lit;
	private boolean opened;
	private boolean showCategory;

	public ModuleCard(Module module) {
		this.module = module;
		this.rows = SettingRow.createAll(module.id(), module.settings());
		this.keyRow = new KeyRow(module);
		this.toggle = new ToggleSwitch(SWITCH_WIDTH, 13, module.isEnabled());
		this.lit = new Smooth(module.isEnabled() ? 1 : 0, 14);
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

	/** Names the category in front of the description, for lists that mix categories. */
	public void showCategory(boolean show) {
		this.showCategory = show;
	}

	/** Height it was drawn with last, or will be drawn with next. */
	public float height(Canvas canvas, float width) {
		return HEADER + open.get() * settingsHeight(canvas, width - 2 * PADDING);
	}

	private float settingsHeight(Canvas canvas, float width) {
		return rows.stream().filter(SettingRow::isShown).map(row -> row.height(canvas, width)).reduce(0F, Float::sum)
				+ KeyRow.HEIGHT + 10;
	}

	/**
	 * @param listeningForKey whether the next key press will be bound to this module
	 * @param onKeyCap called when the user wants to bind a key, or with the right button to clear it
	 */
	public void draw(Ui ui, float x, float y, float width, boolean listeningForKey, Ui.PressHandler onKeyCap) {
		Canvas canvas = ui.canvas;
		open.update(opened ? 1 : 0, ui.seconds);
		float height = height(canvas, width);
		float t = lit.update(module.isEnabled() ? 1 : 0, ui.seconds);

		boolean hovered = ui.button(module.id() + ":card", x, y, width, HEADER, button -> {
			if (button == Ui.RIGHT_BUTTON) {
				module.setEnabled(!module.isEnabled());
			} else {
				setOpened(!opened);
			}
		});
		float h = hover.update(hovered ? 1 : 0, ui.seconds);

		if (hovered) {
			ui.hint(module.description() + " \u00B7 Right-click to switch it on or off");
		}

		int fill = Theme.mix(Theme.mix(Theme.CARD, Theme.CARD_HOVER, h), Theme.accent(0.2F), 0.03F * t);
		int outline = Theme.mix(Theme.mix(Theme.OUTLINE, Theme.OUTLINE_HOVER, h), Theme.OUTLINE_HOVER, t);
		canvas.outlinedRoundRect(x, y, width, height, RADIUS, fill, outline);

		drawTile(canvas, x + 8, y + (HEADER - TILE) / 2, t);
		drawHeader(ui, x, y, width, hovered);

		if (open.get() > 0.01F) {
			ui.clip(x, y + HEADER, width, height - HEADER - 1);
			canvas.rect(x + PADDING, y + HEADER, width - 2 * PADDING, 1, outline);
			drawSettings(ui, x + PADDING, y + HEADER + 5, width - 2 * PADDING, listeningForKey, onKeyCap);
			ui.unclip();
		}
	}

	private void drawTile(Canvas canvas, float x, float y, float t) {
		canvas.roundRect(x, y, TILE, TILE, 5, Theme.TILE);

		if (t > 0.01F) {
			canvas.roundRect(x, y, TILE, TILE, 5, Theme.fade(Theme.primary(), 0.25F * t));
		}

		canvas.icon(module.icon(), x + TILE / 2, y + TILE / 2, 12, Theme.mix(Theme.TEXT_MUTED, Theme.TEXT, t));
	}

	private void drawHeader(Ui ui, float x, float y, float width, boolean hovered) {
		Canvas canvas = ui.canvas;
		float centerY = y + HEADER / 2;
		float switchX = x + width - PADDING - SWITCH_WIDTH;
		ui.button(module.id() + ":toggle", switchX - 5, y + 5, SWITCH_WIDTH + 10, HEADER - 10,
				button -> module.setEnabled(!module.isEnabled()));
		toggle.draw(ui, switchX, centerY, module.isEnabled());
		float textEnd = switchX - 8;

		if (hovered || module.isFavourite()) {
			Buttons.icon(ui, module.id() + ":favourite", Icon.STAR, switchX - 17, centerY,
					module.isFavourite() ? Theme.WARNING : Theme.TEXT_MUTED,
					module.isFavourite() ? "Take this off your favourites" : "Add this to your favourites",
					() -> module.setFavourite(!module.isFavourite()));
			textEnd -= 22;
		}

		if (module.key() != Module.NO_KEY) {
			String key = KeyRow.nameOf(module.key());

			if (KeyRow.capWidth(canvas, key) <= MAX_CAP_WIDTH) {
				textEnd -= KeyRow.capWidth(canvas, key);
				KeyRow.drawCap(canvas, key, textEnd, centerY, Theme.CHIP, Theme.TEXT_MUTED);
				textEnd -= 6;
			}
		}

		float left = x + TEXT_LEFT;
		canvas.text(canvas.fit(module.name(), TextStyle.STRONG, textEnd - left), left, centerY - 6, TextStyle.STRONG, Theme.TEXT);
		String line = showCategory ? module.category().label() + " \u00B7 " + module.description() : module.description();
		canvas.text(canvas.fit(line, TextStyle.SMALL, textEnd - left), left, centerY + 7, TextStyle.SMALL, Theme.TEXT_MUTED);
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
