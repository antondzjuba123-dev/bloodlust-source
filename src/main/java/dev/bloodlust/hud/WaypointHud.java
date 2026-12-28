package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.gui.render.WorldToScreen;
import dev.bloodlust.module.world.WaypointsModule;
import dev.bloodlust.waypoint.Waypoint;
import java.util.Comparator;
import net.minecraft.client.player.LocalPlayer;

/** A label with the name and distance of every waypoint you are looking towards. */
final class WaypointHud {
	private static final float HEIGHT = 16;
	private static final float TILE = 12;
	private static final float MAX_NAME_WIDTH = 120;

	private final WaypointsModule waypoints;

	WaypointHud(WaypointsModule waypoints) {
		this.waypoints = waypoints;
	}

	void render(Canvas canvas, LocalPlayer player) {
		waypoints.shown(player).stream()
				.sorted(Comparator.comparingDouble(waypoint -> -WaypointsModule.distance(player, waypoint)))
				.forEach(waypoint -> WorldToScreen.locate(waypoint.labelPosition()).ifPresent(spot ->
						draw(canvas, waypoint, WaypointsModule.distance(player, waypoint),
								spot.x * canvas.screenWidth(), spot.y * canvas.screenHeight())));
	}

	private static void draw(Canvas canvas, Waypoint waypoint, double away, float centerX, float centerY) {
		String name = canvas.fit(waypoint.name(), TextStyle.SMALL_STRONG, MAX_NAME_WIDTH);
		String distance = Math.round(away) + " m";
		float nameWidth = canvas.textWidth(name, TextStyle.SMALL_STRONG);
		float width = TILE + 7 + nameWidth + 5 + canvas.textWidth(distance, TextStyle.SMALL) + 6;

		canvas.begin(centerX - width / 2, centerY - HEIGHT / 2);
		canvas.outlinedRoundRect(0, 0, width, HEIGHT, 5, Theme.HUD, Theme.HUD_OUTLINE);

		if (waypoint.death()) {
			canvas.roundRect(2, 2, TILE, TILE, 4, Theme.DANGER);
		} else {
			canvas.accentRoundRect(2, 2, TILE, TILE, 4, 0.3F, 1);
		}

		canvas.icon(waypoint.death() ? Icon.SKULL : Icon.MAP_PIN, 2 + TILE / 2, 2 + TILE / 2, 10, Theme.TEXT_ON_ACCENT);
		canvas.text(name, TILE + 7, HEIGHT / 2, TextStyle.SMALL_STRONG, Theme.TEXT);
		canvas.text(distance, TILE + 12 + nameWidth, HEIGHT / 2, TextStyle.SMALL, Theme.TEXT_MUTED);
		canvas.end();
	}
}
