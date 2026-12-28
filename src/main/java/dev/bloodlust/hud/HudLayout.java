package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Area;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.Setting;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * Where the player wants the panels, as a distance from their usual place. It is a share of the screen, so the layout
 * fits a window of any size.
 */
public final class HudLayout {
	private static final float MARGIN = 6;
	private static final float SAMPLE_WIDTH = 120;
	private static final float FULL_OPACITY = 100;

	private final Map<HudPanel, Place> places = new EnumMap<>(HudPanel.class);

	public HudLayout() {
		for (HudPanel panel : HudPanel.values()) {
			places.put(panel, new Place(panel));
		}
	}

	public List<Setting<?>> settings() {
		List<Setting<?>> settings = new ArrayList<>();
		places.values().forEach(place -> settings.addAll(List.of(place.x, place.y, place.opacity)));
		return List.copyOf(settings);
	}

	/** How opaque the panel is, in percent. */
	public int opacity(HudPanel panel) {
		return (int) Math.round(places.get(panel).opacity.get());
	}

	/** Makes the panel more opaque for positive steps, and more see-through for negative ones. */
	public void changeOpacity(HudPanel panel, int steps) {
		places.get(panel).opacity.nudge(steps);
	}

	public boolean isMoved(HudPanel panel) {
		Place place = places.get(panel);
		return place.x.get() != 0 || place.y.get() != 0;
	}

	/** Whether it was moved up so far that there is more room below it than above. */
	boolean isRaised(HudPanel panel) {
		return places.get(panel).y.get() < -0.5;
	}

	void startFrame() {
		places.values().forEach(place -> place.drawn = null);
	}

	/** @param push how far its neighbours push the panel down, or up if it is negative */
	void begin(Canvas canvas, HudPanel panel, float push) {
		Place place = places.get(panel);
		place.push = push;
		canvas.startPanel(place.x.get().floatValue() * canvas.screenWidth(), place.y.get().floatValue() * canvas.screenHeight(),
				place.opacity.get().floatValue() / FULL_OPACITY);
	}

	void end(Canvas canvas, HudPanel panel) {
		places.get(panel).drawn = canvas.endPanel();
	}

	/** Where the panel is on the screen right now, or null if it is not there. */
	public @Nullable Area area(HudPanel panel) {
		return places.get(panel).drawn;
	}

	/** Where a panel would be that only shows up now and then, or null if it is not one of those. */
	public @Nullable Area sample(HudPanel panel, Canvas canvas) {
		float middle = canvas.screenWidth() / 2;
		float x = shiftX(panel, canvas);
		float y = shiftY(panel, canvas);

		return switch (panel) {
			case TARGET -> new Area(middle - TargetHud.WIDTH / 2 + x, canvas.screenHeight() * TargetHud.TOP + y, TargetHud.WIDTH,
					TargetHud.HEIGHT);
			case LAG -> new Area(middle - SAMPLE_WIDTH / 2 + x, canvas.screenHeight() * LagHud.TOP + y, SAMPLE_WIDTH,
					LagHud.HEIGHT);
			case NOTIFICATIONS -> new Area(canvas.screenWidth() - MARGIN - SAMPLE_WIDTH + x,
					canvas.screenHeight() - MARGIN - Toasts.HEIGHT + y, SAMPLE_WIDTH, Toasts.HEIGHT);
			default -> null;
		};
	}

	/** How far right of its usual place the panel is, in canvas units. */
	public float shiftX(HudPanel panel, Canvas canvas) {
		return places.get(panel).x.get().floatValue() * canvas.screenWidth();
	}

	/** How far below its usual place the panel is, as if it had no neighbours. */
	public float shiftY(HudPanel panel, Canvas canvas) {
		Place place = places.get(panel);
		return place.y.get().floatValue() * canvas.screenHeight() + place.push;
	}

	public void move(HudPanel panel, float shiftX, float shiftY, Canvas canvas) {
		Place place = places.get(panel);
		place.x.set((double) shiftX / canvas.screenWidth());
		place.y.set((double) shiftY / canvas.screenHeight());
	}

	public void reset(HudPanel panel) {
		places.get(panel).x.reset();
		places.get(panel).y.reset();
		places.get(panel).opacity.reset();
	}

	public void resetAll() {
		places.keySet().forEach(this::reset);
	}

	private static final class Place {
		final NumberSetting x;
		final NumberSetting y;
		final NumberSetting opacity;
		float push;
		@Nullable Area drawn;

		Place(HudPanel panel) {
			String id = panel.name().toLowerCase(Locale.ROOT);
			x = new NumberSetting(id + "_x", panel.label() + " to the right", 0, -1, 1, 0.001, "");
			y = new NumberSetting(id + "_y", panel.label() + " down", 0, -1, 1, 0.001, "");
			opacity = new NumberSetting(id + "_opacity", panel.label() + " opacity", FULL_OPACITY, 20, FULL_OPACITY, 5, "%");
		}
	}
}
