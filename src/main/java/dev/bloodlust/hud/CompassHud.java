package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.visuals.CompassHudModule;
import dev.bloodlust.module.world.WaypointsModule;
import dev.bloodlust.waypoint.Waypoint;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/** A bar at the top with the directions you can see, your heading and your waypoints. */
final class CompassHud {
	private static final float MARGIN = 6;
	private static final float BAR_HEIGHT = 18;
	private static final float TEXT_ROW = 12;
	private static final float RADIUS = 7;
	/** How many degrees fit in the bar. */
	private static final float SPAN = 180;
	private static final int TICK_EVERY = 15;
	private static final String[] POINTS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
	private static final float DEGREES_PER_POINT = 45;
	/** A waypoint this close to the middle gets its name shown. */
	private static final float CENTERED = 6;
	private static final float MAX_NAME_WIDTH = 120;
	private static final float EDGE_FADE = 0.3F;

	private final CompassHudModule options;

	CompassHud(CompassHudModule options) {
		this.options = options;
	}

	void render(Canvas canvas, LocalPlayer player, float partialTick) {
		if (!options.isActive()) {
			return;
		}

		float width = Math.min(options.width.get().floatValue(), canvas.screenWidth() - 2 * MARGIN);
		float height = BAR_HEIGHT + (options.showDegrees.get() ? TEXT_ROW : 0);
		float middle = width / 2;
		float perDegree = width / SPAN;
		// Clockwise from north. The game counts yaw from south, towards the west.
		float heading = Mth.wrapDegrees(player.getViewYRot(partialTick) + 180);

		canvas.begin((canvas.screenWidth() - width) / 2, MARGIN);
		canvas.outlinedRoundRect(0, 0, width, height, RADIUS, Theme.HUD, Theme.HUD_OUTLINE);
		canvas.clip(RADIUS / 2, 0, width - RADIUS, height);
		drawScale(canvas, heading, middle, perDegree);
		Waypoint centered = drawMarkers(canvas, player, heading, middle, perDegree);
		canvas.unclip();
		canvas.setAlpha(1);

		canvas.rect(middle - 0.5F, 2, 1, BAR_HEIGHT - 4, Theme.highlight());

		if (options.showDegrees.get()) {
			String text = Math.round(Mth.positiveModulo(heading, 360)) % 360 + "\u00B0";

			if (centered != null) {
				text += "   " + canvas.fit(centered.name(), TextStyle.SMALL, MAX_NAME_WIDTH) + "  "
						+ Math.round(WaypointsModule.distance(player, centered)) + " m";
			}

			canvas.textCentered(text, middle, BAR_HEIGHT + TEXT_ROW / 2 - 2, TextStyle.SMALL_STRONG, Theme.TEXT);
		}

		canvas.end();
	}

	private void drawScale(Canvas canvas, float heading, float middle, float perDegree) {
		int first = Mth.floor((heading - SPAN / 2) / TICK_EVERY);
		int last = Mth.ceil((heading + SPAN / 2) / TICK_EVERY);

		for (int i = first; i <= last; i++) {
			float bearing = i * TICK_EVERY;
			float offset = bearing - heading;
			canvas.setAlpha(fade(Math.abs(offset)));
			float x = middle + offset * perDegree;
			float normal = Mth.positiveModulo(bearing, 360);

			if (normal % DEGREES_PER_POINT == 0) {
				String name = POINTS[(int) (normal / DEGREES_PER_POINT)];
				boolean cardinal = name.length() == 1;
				canvas.textCentered(name, x, BAR_HEIGHT / 2 - 1, cardinal ? TextStyle.STRONG : TextStyle.SMALL_STRONG,
						name.equals("N") ? Theme.highlight() : cardinal ? Theme.TEXT : Theme.TEXT_MUTED);
			} else {
				canvas.rect(x - 0.25F, BAR_HEIGHT - 7, 0.5F, 4, Theme.TEXT_MUTED);
			}
		}
	}

	/** Returns the waypoint that is in the middle of the bar, if there is one. */
	private @Nullable Waypoint drawMarkers(Canvas canvas, LocalPlayer player, float heading, float middle, float perDegree) {
		Waypoint centered = null;
		float closest = CENTERED;

		for (Waypoint waypoint : options.markers(player)) {
			double dx = waypoint.pos().getX() + 0.5 - player.getX();
			double dz = waypoint.pos().getZ() + 0.5 - player.getZ();
			float bearing = (float) Math.toDegrees(Math.atan2(-dx, dz)) + 180;
			float offset = Mth.wrapDegrees(bearing - heading);

			if (Math.abs(offset) > SPAN / 2) {
				continue;
			}

			canvas.setAlpha(fade(Math.abs(offset)));
			canvas.icon(waypoint.death() ? Icon.SKULL : Icon.MAP_PIN, middle + offset * perDegree, BAR_HEIGHT - 6, 10,
					waypoint.death() ? Theme.DANGER : Theme.highlight());

			if (Math.abs(offset) < closest) {
				closest = Math.abs(offset);
				centered = waypoint;
			}
		}

		return centered;
	}

	/** Things near the ends of the bar fade out. */
	private static float fade(float degreesFromMiddle) {
		return Math.clamp((SPAN / 2 - degreesFromMiddle) / (SPAN / 2 * EDGE_FADE), 0, 1);
	}
}
