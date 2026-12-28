package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import java.util.List;

/** Rows of a name and a value on a dark panel at the left edge. */
final class FactPanel {
	private static final float MARGIN = 6;
	private static final float PADDING = 8;
	private static final float ROW = 12;
	private static final float COLUMN_GAP = 10;
	private static final float RADIUS = 5;

	private FactPanel() {
	}

	/**
	 * @param top where the panel above ends, in canvas units
	 * @param title the first row, or nothing
	 * @return where this panel ends, or {@code top} if there is nothing to show
	 */
	static float draw(Canvas canvas, float top, String title, List<Fact> facts) {
		if (facts.isEmpty()) {
			return top;
		}

		float labels = 0;
		float values = 0;

		for (Fact fact : facts) {
			labels = Math.max(labels, canvas.textWidth(fact.label(), TextStyle.SMALL));
			values = Math.max(values, canvas.textWidth(fact.value(), TextStyle.SMALL_STRONG));
		}

		int titleRows = title.isEmpty() ? 0 : 1;
		float height = (facts.size() + titleRows) * ROW + PADDING;
		float left = PADDING + 5;
		float valueX = left + labels + COLUMN_GAP;
		float width = Math.max(valueX + values, left + canvas.textWidth(title, TextStyle.SMALL_STRONG)) + PADDING;

		canvas.begin(MARGIN, top + MARGIN);
		canvas.outlinedRoundRect(0, 0, width, height, RADIUS, Theme.HUD, Theme.HUD_OUTLINE);
		canvas.verticalFade(6, 6, 1.5F, height - 12, Theme.primary(), Theme.highlight());

		if (titleRows > 0) {
			canvas.text(title, left, (PADDING + ROW) / 2, TextStyle.SMALL_STRONG, Theme.highlight());
		}

		for (int i = 0; i < facts.size(); i++) {
			float centerY = PADDING / 2 + (i + titleRows + 0.5F) * ROW;
			canvas.text(facts.get(i).label(), left, centerY, TextStyle.SMALL, Theme.TEXT_MUTED);
			canvas.text(facts.get(i).value(), valueX, centerY, TextStyle.SMALL_STRONG, Theme.TEXT);
		}

		canvas.end();
		return top + MARGIN + height;
	}
}
