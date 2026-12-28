package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.visuals.SpeedUnit;
import dev.bloodlust.module.visuals.SpeedometerModule;
import java.util.Arrays;
import java.util.Locale;

/** A small graph of your speed over the last seconds. Sits below the other panels in the top left corner. */
final class SpeedometerHud {
	private static final float MARGIN = 6;
	private static final float PADDING = 8;
	private static final float RADIUS = 7;
	private static final float TITLE_ROW = 12;
	private static final float WIDTH = 130;
	private static final float GRAPH_HEIGHT = 34;
	private static final int COLUMNS = 60;
	/** The graph is never scaled below this, in blocks per second, so that standing still looks flat. */
	private static final float SMALLEST_SCALE = 5;

	private final SpeedometerModule options;
	private final float[] columns = new float[COLUMNS];

	SpeedometerHud(SpeedometerModule options) {
		this.options = options;
	}

	/**
	 * @param top where the panels above end, in canvas units
	 * @return where this panel ends, or {@code top} if it is not there
	 */
	float render(Canvas canvas, float top) {
		if (!options.isActive()) {
			return top;
		}

		SpeedUnit unit = options.unit.get();
		int window = options.window();
		float highest = 0;
		Arrays.fill(columns, 0);

		// Newest on the right.
		for (int column = 0; column < COLUMNS; column++) {
			int newest = (COLUMNS - 1 - column) * window / COLUMNS;
			int oldest = Math.max(newest + 1, (COLUMNS - column) * window / COLUMNS);

			for (int ago = newest; ago < oldest; ago++) {
				columns[column] = Math.max(columns[column], options.speedAgo(ago));
			}

			highest = Math.max(highest, columns[column]);
		}

		float peak = Math.max(highest, SMALLEST_SCALE);
		float height = PADDING + TITLE_ROW + GRAPH_HEIGHT + PADDING;
		float inner = WIDTH - 2 * PADDING;
		float bar = inner / COLUMNS;
		float floor = height - PADDING;

		canvas.begin(MARGIN, top + MARGIN);
		canvas.outlinedRoundRect(0, 0, WIDTH, height, RADIUS, Theme.HUD, Theme.HUD_OUTLINE);
		canvas.text("Speed", PADDING, PADDING / 2 + TITLE_ROW / 2, TextStyle.SMALL_STRONG, Theme.highlight());
		canvas.textRight(describe(options.speedAgo(0), unit), WIDTH - PADDING, PADDING / 2 + TITLE_ROW / 2, TextStyle.SMALL_STRONG,
				Theme.TEXT);
		canvas.rect(PADDING, floor, inner, 0.5F, Theme.HUD_OUTLINE);

		for (int column = 0; column < COLUMNS; column++) {
			float share = columns[column] / peak;

			if (share > 0.01F) {
				canvas.rect(PADDING + column * bar, floor - share * GRAPH_HEIGHT, Math.max(bar - 0.3F, 0.5F), share * GRAPH_HEIGHT,
						Theme.mix(Theme.primary(), Theme.highlight(), share));
			}
		}

		canvas.textRight("max " + describe(highest, unit), WIDTH - PADDING, PADDING / 2 + TITLE_ROW + 3, TextStyle.SMALL,
				Theme.TEXT_MUTED);
		canvas.end();
		return top + MARGIN + height;
	}

	private static String describe(float blocksPerSecond, SpeedUnit unit) {
		return String.format(Locale.ROOT, "%.1f %s", unit.convert(blocksPerSecond), unit.suffix());
	}
}
