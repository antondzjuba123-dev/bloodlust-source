package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.setting.NumberSetting;

/** Drag to change, right-click to go back to the default. */
final class SliderRow extends SettingRow {
	private static final float TRACK_HEIGHT = 3;
	private static final float KNOB_RADIUS = 4;

	private final NumberSetting setting;
	private final Smooth position;
	private final Smooth hover = new Smooth(0, 16);

	SliderRow(String id, NumberSetting setting) {
		super(id);
		this.setting = setting;
		this.position = new Smooth((float) setting.fraction(), 22);
	}

	@Override
	public float height(Canvas canvas, float width) {
		return 30;
	}

	@Override
	public void draw(Ui ui, float x, float y, float width) {
		Canvas canvas = ui.canvas;
		float trackY = y + 21;
		float usable = width - 2 * KNOB_RADIUS;

		boolean hovered = ui.draggable(id, x, y + 13, width, 16, button -> {
			if (button == Ui.RIGHT_BUTTON) {
				setting.reset();
			}
		}, mouseX -> setting.setFraction(Math.clamp((mouseX - x - KNOB_RADIUS) / usable, 0.0F, 1.0F)));

		if (hovered) {
			ui.hint("Drag to change, right-click for the default");
		}

		canvas.text(setting.name(), x, y + 6, TextStyle.SMALL, Theme.TEXT_MUTED);
		canvas.textRight(setting.display(), x + width, y + 6, TextStyle.SMALL_STRONG, Theme.TEXT);

		float t = position.update((float) setting.fraction(), ui.seconds);
		float knobX = x + KNOB_RADIUS + usable * t;
		float top = trackY - TRACK_HEIGHT / 2;
		canvas.roundRect(x, top, width, TRACK_HEIGHT, TRACK_HEIGHT / 2, Theme.CONTROL);
		canvas.accentRoundRect(x, top, knobX - x, TRACK_HEIGHT, TRACK_HEIGHT / 2, 0, t);

		float grow = hover.update(hovered ? 1 : 0, ui.seconds);
		canvas.circle(knobX, trackY, KNOB_RADIUS + 2.5F * grow, Theme.fade(Theme.accent(t), 0.3F * grow));
		canvas.circle(knobX, trackY, KNOB_RADIUS, 0xFFFFFFFF);
	}
}
