package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.setting.Labeled;
import dev.bloodlust.setting.OptionSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A label with one chip per option. Chips that don't fit next to the label go underneath, on as many lines as needed. */
final class ChipsRow<E extends Enum<E> & Labeled> extends SettingRow {
	private static final float CHIP_HEIGHT = 15;
	private static final float GAP = 4;
	private static final float LABEL_LINE = 15;
	private static final float PADDING = 3;

	private final String label;
	private final OptionSetting<E> setting;
	private final List<Smooth> selected = new ArrayList<>();

	ChipsRow(String id, String label, OptionSetting<E> setting) {
		super(id);
		this.label = label;
		this.setting = setting;
		setting.options().forEach(option -> selected.add(new Smooth(setting.isSelected(option) ? 1 : 0, 16)));
	}

	@Override
	public float height(Canvas canvas, float width) {
		Chip last = layOut(canvas, width).getLast();
		return last.y + CHIP_HEIGHT + PADDING;
	}

	private List<Chip> layOut(Canvas canvas, float width) {
		List<Float> widths = setting.options().stream()
				.map(option -> canvas.textWidth(option.label(), TextStyle.SMALL_STRONG) + 13).toList();
		float total = widths.stream().reduce(-GAP, (sum, chip) -> sum + chip + GAP);
		float besideLabel = width - canvas.textWidth(label, TextStyle.SMALL) - 10;
		boolean oneLine = total <= besideLabel;
		float x = oneLine ? width - total : 0;
		float y = oneLine ? PADDING : LABEL_LINE;
		List<Chip> chips = new ArrayList<>();

		for (float chipWidth : widths) {
			if (!oneLine && x > 0 && x + chipWidth > width) {
				x = 0;
				y += CHIP_HEIGHT + GAP;
			}

			chips.add(new Chip(x, y, chipWidth));
			x += chipWidth + GAP;
		}

		return chips;
	}

	@Override
	public void draw(Ui ui, float x, float y, float width) {
		Canvas canvas = ui.canvas;
		List<Chip> chips = layOut(canvas, width);
		List<E> options = setting.options();
		boolean oneLine = chips.getFirst().y < LABEL_LINE;
		canvas.text(label, x, y + (oneLine ? PADDING + CHIP_HEIGHT / 2 : 7), TextStyle.SMALL, Theme.TEXT_MUTED);

		for (int i = 0; i < chips.size(); i++) {
			E option = options.get(i);
			Chip chip = chips.get(i);
			float left = x + chip.x;
			float top = y + chip.y;
			String chipId = id + "." + option.name().toLowerCase(Locale.ROOT);
			boolean hovered = ui.button(chipId, left, top, chip.width, CHIP_HEIGHT, button -> {
				if (button == Ui.RIGHT_BUTTON) {
					setting.reset();
				} else {
					setting.choose(option);
				}
			});

			if (hovered) {
				ui.hint("Click to choose, right-click for the default");
			}

			float t = selected.get(i).update(setting.isSelected(option) ? 1 : 0, ui.seconds);
			int fill = Theme.mix(hovered ? Theme.CHIP_HOVER : Theme.CHIP, Theme.fade(Theme.primary(), 0.45F), t);
			canvas.roundRect(left, top, chip.width, CHIP_HEIGHT, 4, fill);
			canvas.textCentered(option.label(), left + chip.width / 2, top + CHIP_HEIGHT / 2, TextStyle.SMALL_STRONG,
					Theme.mix(hovered ? Theme.TEXT : Theme.TEXT_MUTED, Theme.TEXT, t));
		}
	}

	private record Chip(float x, float y, float width) {
	}
}
