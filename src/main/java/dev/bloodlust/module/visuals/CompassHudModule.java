package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.world.WaypointsModule;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.waypoint.Waypoint;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;

/** Chooses what the compass bar shows. {@link dev.bloodlust.hud.CompassHud} draws it. */
public final class CompassHudModule extends Module {
	public final NumberSetting width = add(new NumberSetting("width", "Width", 300, 150, 600, 10, ""));
	public final BooleanSetting showWaypoints = add(new BooleanSetting("show_waypoints", "Show waypoints", true));
	public final BooleanSetting showDegrees = add(new BooleanSetting("show_degrees", "Show degrees", true));

	private final WaypointsModule waypoints;

	public CompassHudModule(WaypointsModule waypoints) {
		super("compass_hud", "Compass HUD", "A compass bar at the top", Category.VISUALS, Icon.POINTER);
		alsoKnownAs("Compass", "DirectionBar");
		this.waypoints = waypoints;
	}

	/** The waypoints to mark on the bar. Same as the Waypoints module shows, so it needs that one switched on. */
	public List<Waypoint> markers(LocalPlayer player) {
		return showWaypoints.get() ? waypoints.shown(player) : List.of();
	}
}
