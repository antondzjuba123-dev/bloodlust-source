package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.Theme;

/** A part of the window whose contents can be taller than it is. The edges fade out where there is more to see. */
public final class ScrollArea {
	private static final float STEP = 36;
	private static final float FADE = 14;
	private static final float BAR_WIDTH = 2;

	private final Smooth position = new Smooth(0, 20);
	/** Between the contents and the scroll bar. Negative to draw the bar on top of them. */
	private final float barGap;
	private float goal;
	private float limit;
	/** Set after {@link #restore}: the new contents have not been measured yet, so the old limit means nothing. */
	private boolean unmeasured;
	private float x;
	private float y;
	private float width;
	private float height;

	public ScrollArea() {
		this(5);
	}

	public ScrollArea(float barGap) {
		this.barGap = barGap;
	}

	/** Starts drawing the contents. Returns where their top goes. */
	public float begin(Ui ui, float x, float y, float width, float height) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		if (!unmeasured) {
			goal = Math.clamp(goal, 0, limit);
		}

		position.update(goal, ui.seconds);
		ui.clip(x - 2, y, width + 4, height);
		return y - offset();
	}

	/** @param contentHeight how tall the contents turned out to be */
	public void end(Ui ui, float contentHeight) {
		ui.unclip();
		limit = Math.max(0, contentHeight - height);

		if (unmeasured) {
			unmeasured = false;
			goal = Math.clamp(goal, 0, limit);
			position.snap(goal);
		}

		if (limit == 0) {
			return;
		}

		int clear = Theme.fade(Theme.WINDOW, 0);
		float above = Math.min(offset(), FADE);
		float below = Math.min(limit - offset(), FADE);
		ui.canvas.verticalFade(x - 2, y - 1, width + 4, above, Theme.WINDOW, clear);
		ui.canvas.verticalFade(x - 2, y + height - below, width + 4, below + 1, clear, Theme.WINDOW);

		float bar = Math.max(20, height * height / (height + limit));
		float barY = y + (height - bar) * (offset() / limit);
		ui.canvas.roundRect(x + width + barGap, barY, BAR_WIDTH, bar, BAR_WIDTH / 2, Theme.CONTROL);
	}

	private float offset() {
		return Math.clamp(position.get(), 0, limit);
	}

	public void scroll(double notches) {
		goal = Math.clamp(goal - (float) notches * STEP, 0, limit);
	}

	public void toTop() {
		goal = 0;
		position.snap(0);
	}

	/** How far down the contents are scrolled, to come back to with {@link #restore}. */
	public float position() {
		return goal;
	}

	/** Jumps to a position that was saved earlier, as far as the new contents allow. */
	public void restore(float saved) {
		goal = saved;
		position.snap(saved);
		unmeasured = true;
	}
}
