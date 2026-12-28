package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.Theme;

/** An animated on/off switch. Only draws; the owner decides what is clickable. */
public final class ToggleSwitch {
	private final float width;
	private final float height;
	private final Smooth position;

	public ToggleSwitch(float width, float height, boolean on) {
		this.width = width;
		this.height = height;
		this.position = new Smooth(on ? 1 : 0, 16);
	}

	public void draw(Ui ui, float x, float centerY, boolean on) {
		Canvas canvas = ui.canvas;
		float t = position.update(on ? 1 : 0, ui.seconds);
		float top = centerY - height / 2;
		float radius = height / 2;

		canvas.roundRect(x, top, width, height, radius, Theme.CONTROL);

		if (t > 0.01F) {
			// The accent grows out from the left edge together with the knob.
			canvas.accentRoundRect(x, top, height + (width - height) * t, height, radius, 0, t);
		}

		float knob = x + radius + (width - height) * t;
		canvas.circle(knob, centerY, radius - 2, Theme.mix(Theme.TEXT_MUTED, 0xFFFFFFFF, t));
	}
}
