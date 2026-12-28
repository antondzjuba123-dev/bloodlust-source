package dev.bloodlust.gui;

import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.Setting;
import java.util.List;

/**
 * Where the menu is and how big it is. The position is a share of the screen, like the HUD panels, so it fits a window of
 * any size. The size is 0 until the player resizes the menu.
 */
public final class MenuWindow {
	public static final float DEFAULT_WIDTH = 640;
	public static final float DEFAULT_HEIGHT = 372;
	private static final float MIN_WIDTH = 460;
	private static final float MIN_HEIGHT = 300;
	private static final float MARGIN = 6;

	private final NumberSetting x = new NumberSetting("x", "Menu to the right", 0, -1, 1, 0.001, "");
	private final NumberSetting y = new NumberSetting("y", "Menu down", 0, -1, 1, 0.001, "");
	private final NumberSetting width = new NumberSetting("width", "Menu width", 0, 0, 5000, 1, "");
	private final NumberSetting height = new NumberSetting("height", "Menu height", 0, 0, 5000, 1, "");

	/** Where the menu is on the screen, in canvas units. */
	public record Frame(float x, float y, float width, float height) {
	}

	public List<Setting<?>> settings() {
		return List.of(x, y, width, height);
	}

	/** The menu as it fits on a screen of this size. It never leaves the screen, whatever was saved. */
	public Frame frame(float screenWidth, float screenHeight) {
		float w = fit(width.get().floatValue(), DEFAULT_WIDTH, MIN_WIDTH, screenWidth);
		float h = fit(height.get().floatValue(), DEFAULT_HEIGHT, MIN_HEIGHT, screenHeight);
		float left = (screenWidth - w) / 2 + x.get().floatValue() * screenWidth;
		float top = (screenHeight - h) / 2 + y.get().floatValue() * screenHeight;
		return new Frame(Math.clamp(left, MARGIN, Math.max(MARGIN, screenWidth - w - MARGIN)),
				Math.clamp(top, MARGIN, Math.max(MARGIN, screenHeight - h - MARGIN)), w, h);
	}

	/** Puts the menu where the player dragged it. */
	public void place(Frame wanted, float screenWidth, float screenHeight) {
		float w = fit(wanted.width(), DEFAULT_WIDTH, MIN_WIDTH, screenWidth);
		float h = fit(wanted.height(), DEFAULT_HEIGHT, MIN_HEIGHT, screenHeight);
		// Kept on the screen here as well, or the menu would stay stuck at an edge until the mouse came back.
		float left = Math.clamp(wanted.x(), MARGIN, Math.max(MARGIN, screenWidth - w - MARGIN));
		float top = Math.clamp(wanted.y(), MARGIN, Math.max(MARGIN, screenHeight - h - MARGIN));
		width.set((double) w);
		height.set((double) h);
		x.set((double) ((left - (screenWidth - w) / 2) / screenWidth));
		y.set((double) ((top - (screenHeight - h) / 2) / screenHeight));
	}

	/** Back in the middle of the screen, at the usual size. */
	public void reset() {
		settings().forEach(Setting::reset);
	}

	private static float fit(float wanted, float usual, float smallest, float room) {
		float most = Math.max(1, room - 2 * MARGIN);
		return Math.clamp(wanted > 0 ? wanted : usual, Math.min(smallest, most), most);
	}
}
