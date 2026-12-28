package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.setting.BooleanSetting;

/** The whole row can be clicked, not just the switch. */
final class SwitchRow extends SettingRow {
	private static final float HEIGHT = 18;
	private static final float SWITCH_WIDTH = 20;

	private final BooleanSetting setting;
	private final ToggleSwitch toggle;

	SwitchRow(String id, BooleanSetting setting) {
		super(id);
		this.setting = setting;
		this.toggle = new ToggleSwitch(SWITCH_WIDTH, 11, setting.get());
	}

	@Override
	public float height(Canvas canvas, float width) {
		return HEIGHT;
	}

	@Override
	public void draw(Ui ui, float x, float y, float width) {
		float centerY = y + HEIGHT / 2;
		boolean hovered = ui.button(id, x, y, width, HEIGHT, button -> {
			if (button == Ui.RIGHT_BUTTON) {
				setting.reset();
			} else {
				setting.toggle();
			}
		});

		if (hovered) {
			ui.hint("Click to switch, right-click for the default");
		}

		String label = ui.canvas.fit(setting.name(), TextStyle.SMALL, width - SWITCH_WIDTH - 6);
		ui.canvas.text(label, x, centerY, TextStyle.SMALL, hovered ? Theme.TEXT : Theme.TEXT_MUTED);
		toggle.draw(ui, x + width - SWITCH_WIDTH, centerY, setting.get());
	}
}
