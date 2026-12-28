package dev.bloodlust.gui;

import dev.bloodlust.module.Category;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.Setting;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Where each category panel is and whether it is rolled up. A panel nobody has moved yet is placed in a row along the top,
 * and in more rows if the screen is too narrow. Positions are saved with the other settings.
 */
public final class PanelLayout {
	private static final float WIDTH = 136;
	/** Panels get this narrow to stay next to each other. On an even narrower screen they go in more rows. */
	private static final float MIN_WIDTH = 112;
	/** Where the first row of panels starts: below the bar along the top. */
	public static final float TOP = 48;
	private static final float MARGIN = 10;
	private static final float GAP = 6;
	private static final float UNPLACED = -1;

	private final Map<Category, NumberSetting> xs = new EnumMap<>(Category.class);
	private final Map<Category, NumberSetting> ys = new EnumMap<>(Category.class);
	private final Map<Category, BooleanSetting> rolledUp = new EnumMap<>(Category.class);

	/** A panel's top left corner on the screen, in canvas units. */
	public record Spot(float x, float y) {
	}

	public PanelLayout() {
		for (Category category : Category.values()) {
			String name = category.name().toLowerCase();
			xs.put(category, new NumberSetting(name + "_x", category.label() + " panel to the right", UNPLACED, UNPLACED, 8000, 1, ""));
			ys.put(category, new NumberSetting(name + "_y", category.label() + " panel down", UNPLACED, UNPLACED, 8000, 1, ""));
			rolledUp.put(category, new BooleanSetting(name + "_rolled_up", category.label() + " panel rolled up", false));
		}
	}

	public List<Setting<?>> settings() {
		List<Setting<?>> all = new ArrayList<>();

		for (Category category : Category.values()) {
			all.add(xs.get(category));
			all.add(ys.get(category));
			all.add(rolledUp.get(category));
		}

		return all;
	}

	/** Where the panel is on a screen of this size. It never leaves the screen, whatever was saved. */
	public Spot spot(Category category, float screenWidth, float screenHeight) {
		float savedX = xs.get(category).get().floatValue();
		float savedY = ys.get(category).get().floatValue();

		if (savedX == UNPLACED || savedY == UNPLACED) {
			return placeInRow(category, screenWidth, screenHeight);
		}

		return keepOnScreen(savedX, savedY, screenWidth, screenHeight);
	}

	/** How wide every panel is on a screen of this width. */
	public static float width(float screenWidth) {
		float shared = sharedWidth(screenWidth);
		return shared >= MIN_WIDTH ? Math.min(WIDTH, shared) : WIDTH;
	}

	/** How wide the panels are if all of them share one row. */
	private static float sharedWidth(float screenWidth) {
		int count = Category.values().length;
		return (screenWidth - 2 * MARGIN - (count - 1) * GAP) / count;
	}

	/** How wide the first row of panels is, for the bar above it. */
	public static float rowWidth(float screenWidth) {
		return perRow(screenWidth) * (width(screenWidth) + GAP) - GAP;
	}

	private static int perRow(float screenWidth) {
		if (sharedWidth(screenWidth) >= MIN_WIDTH) {
			return Category.values().length;
		}

		return Math.max(1, (int) ((screenWidth - 2 * MARGIN + GAP) / (WIDTH + GAP)));
	}

	/** How far down the next row starts: the rows share the height of the screen, so they never overlap. */
	private static float rowStep(float screenWidth, float screenHeight) {
		int rows = (Category.values().length + perRow(screenWidth) - 1) / perRow(screenWidth);
		return rows <= 1 ? screenHeight : Math.max(120, (screenHeight - TOP - 24 + GAP) / rows);
	}

	/** The most height a panel that nobody has moved may take, or -1 if it may take what is left of the screen. */
	public float roomBelow(Category category, float screenWidth, float screenHeight) {
		if (xs.get(category).get().floatValue() != UNPLACED && ys.get(category).get().floatValue() != UNPLACED) {
			return -1;
		}

		int rows = (Category.values().length + perRow(screenWidth) - 1) / perRow(screenWidth);
		return rows <= 1 ? -1 : rowStep(screenWidth, screenHeight) - GAP;
	}

	private static Spot placeInRow(Category category, float screenWidth, float screenHeight) {
		int perRow = perRow(screenWidth);
		int index = category.ordinal();
		int inThisRow = Math.min(perRow, Category.values().length - index / perRow * perRow);
		float width = width(screenWidth);
		float rowWidth = inThisRow * (width + GAP) - GAP;
		float left = Math.max(MARGIN, (screenWidth - rowWidth) / 2);
		return new Spot(left + index % perRow * (width + GAP), TOP + index / perRow * rowStep(screenWidth, screenHeight));
	}

	/** Keeps at least the header of a panel on the screen. */
	public static Spot keepOnScreen(float x, float y, float screenWidth, float screenHeight) {
		return new Spot(Math.clamp(x, 4, Math.max(4, screenWidth - width(screenWidth) - 4)),
				Math.clamp(y, 4, Math.max(4, screenHeight - 40)));
	}

	public void move(Category category, float x, float y) {
		xs.get(category).set((double) Math.round(x));
		ys.get(category).set((double) Math.round(y));
	}

	public boolean isRolledUp(Category category) {
		return rolledUp.get(category).get();
	}

	public void toggleRolledUp(Category category) {
		BooleanSetting setting = rolledUp.get(category);
		setting.set(!setting.get());
	}

	/** Puts every panel back in its row, unrolled. */
	public void reset() {
		settings().forEach(Setting::reset);
	}
}
