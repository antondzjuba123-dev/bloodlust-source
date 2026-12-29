package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Appearance;
import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Palette;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.setting.Setting;
import java.util.List;
import java.util.Locale;

/** The page with the accent colours and the other choices about the interface itself. */
public final class AppearancePanel {
	private static final float SWATCH_HEIGHT = 48;
	private static final float SWATCH_GAP = 8;
	private static final float HEADING = 15;
	private static final float SECTION_GAP = 14;
	private static final float PADDING = 10;
	private static final float ROW_GAP = 4;
	private static final float BUTTON_HEIGHT = 18;

	private final Appearance appearance;
	private final Runnable movePanels;
	private final Section ownColours;
	private final List<Section> sections;
	private final ScrollArea scroll = new ScrollArea();

	/** @param movePanels opens the screen where the panels can be dragged */
	public AppearancePanel(Appearance appearance, Runnable movePanels) {
		this.appearance = appearance;
		this.movePanels = movePanels;
		this.ownColours = section("Your own colours", appearance.firstHue, appearance.secondHue, appearance.strength);
		this.sections = List.of(
				section("Interface", appearance.size, appearance.font, appearance.darkness, appearance.blur, appearance.floatingPanels),
				section("Notifications", appearance.notifications, appearance.notificationTime),
				section("Sounds", appearance.sounds, appearance.toggleSound, appearance.clickSound, appearance.volume),
				section("Commands", appearance.commands));
	}

	private static Section section(String title, Setting<?>... settings) {
		return new Section(title, SettingRow.createAll("appearance", List.of(settings)));
	}

	public void draw(Ui ui, float x, float y, float width, float height) {
		float top = scroll.begin(ui, x, y, width, height);
		ui.canvas.text(appearance.palette.name(), x, top + 5, TextStyle.SMALL_STRONG, Theme.TEXT_MUTED);
		drawSwatches(ui, x, top + HEADING, width);

		float bottom = drawSection(ui, ownColours, x, top + HEADING + SWATCH_HEIGHT + SECTION_GAP, width);
		Buttons.text(ui, "appearance:hud", "Move the panels on screen", x, bottom, BUTTON_HEIGHT, movePanels);
		bottom += BUTTON_HEIGHT + SECTION_GAP;

		for (Section section : sections) {
			bottom = drawSection(ui, section, x, bottom, width);
		}

		scroll.end(ui, bottom - top);
	}

	/** Returns where the next section goes. */
	private static float drawSection(Ui ui, Section section, float x, float y, float width) {
		List<SettingRow> rows = section.rows.stream().filter(SettingRow::isShown).toList();

		if (rows.isEmpty()) {
			return y;
		}

		Canvas canvas = ui.canvas;
		canvas.text(section.title, x, y + 5, TextStyle.SMALL_STRONG, Theme.TEXT_MUTED);
		float top = y + HEADING;
		float inner = width - 2 * PADDING;
		float height = 2 * PADDING - ROW_GAP;

		for (SettingRow row : rows) {
			height += row.height(canvas, inner) + ROW_GAP;
		}

		canvas.outlinedRoundRect(x, top, width, height, 9, Theme.CARD, Theme.OUTLINE);
		float rowY = top + PADDING;

		for (SettingRow row : rows) {
			row.draw(ui, x + PADDING, rowY, inner);
			rowY += row.height(canvas, inner) + ROW_GAP;
		}

		return top + height + SECTION_GAP;
	}

	private void drawSwatches(Ui ui, float x, float y, float width) {
		Canvas canvas = ui.canvas;
		List<Palette> palettes = appearance.palette.options();
		float swatch = (width - (palettes.size() - 1) * SWATCH_GAP) / palettes.size();

		for (int i = 0; i < palettes.size(); i++) {
			Palette palette = palettes.get(i);
			float left = x + i * (swatch + SWATCH_GAP);
			boolean chosen = appearance.palette.isSelected(palette);
			boolean hovered = ui.button("appearance.palette." + palette.name().toLowerCase(Locale.ROOT), left, y, swatch,
					SWATCH_HEIGHT, button -> appearance.palette.choose(palette));
			canvas.outlinedRoundRect(left, y, swatch, SWATCH_HEIGHT, 9, hovered ? Theme.CARD_HOVER : Theme.CARD,
					chosen ? palette.at(0.5F) : Theme.OUTLINE);
			canvas.gradientRoundRect(left + 5, y + 5, swatch - 10, 22, 6, 0, 1, palette);
			canvas.textCentered(palette.label(), left + swatch / 2, y + SWATCH_HEIGHT - 10, TextStyle.SMALL_STRONG,
					chosen ? Theme.TEXT : Theme.TEXT_MUTED);

			if (chosen) {
				canvas.icon(Icon.CHECK, left + swatch / 2, y + 16, 12, Theme.onAccent());
			}
		}
	}

	public void scroll(double notches) {
		scroll.scroll(notches);
	}

	private record Section(String title, List<SettingRow> rows) {
	}
}
