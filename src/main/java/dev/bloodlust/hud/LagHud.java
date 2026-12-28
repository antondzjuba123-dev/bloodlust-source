package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.online.LagDetectorModule;

/** Lag Detector's warning, in the upper middle of the screen. */
final class LagHud {
	static final float HEIGHT = 20;
	/** As a share of the screen's height. */
	static final float TOP = 0.18F;
	private static final float PADDING = 9;
	private static final float ICON = 12;

	private final LagDetectorModule detector;
	private final Smooth shown = new Smooth(0, 12);
	/** Stays while the warning fades out. */
	private String message = "";

	LagHud(LagDetectorModule detector) {
		this.detector = detector;
	}

	void render(Canvas canvas, float seconds) {
		String latest = detector.message();
		float t = shown.update(latest.isEmpty() ? 0 : 1, seconds);
		message = latest.isEmpty() ? message : latest;

		if (t < 0.02F) {
			return;
		}

		float width = 2 * PADDING + ICON + 5 + canvas.textWidth(message, TextStyle.SMALL_STRONG);
		canvas.begin((canvas.screenWidth() - width) / 2, canvas.screenHeight() * TOP);
		canvas.setAlpha(t);
		canvas.outlinedRoundRect(0, 0, width, HEIGHT, 8, Theme.HUD, Theme.HUD_OUTLINE);
		canvas.icon(Icon.LAG, PADDING + ICON / 2, HEIGHT / 2, (int) ICON, Theme.WARNING);
		canvas.text(message, PADDING + ICON + 5, HEIGHT / 2, TextStyle.SMALL_STRONG, Theme.TEXT);
		canvas.setAlpha(1);
		canvas.end();
	}
}
