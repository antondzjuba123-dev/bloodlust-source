package dev.bloodlust.module.world;

import dev.bloodlust.config.WaypointStore;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.waypoint.Waypoint;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

/** Shows the places you saved. {@link dev.bloodlust.hud.WaypointHud} draws the labels, this draws the beams. */
public final class WaypointsModule extends Module {
	private static final float BEAM_WIDTH = 4;
	private static final float BEAM_ALPHA = 0.7F;
	private static final int BLOCKS_PER_CHUNK = 16;

	public final NumberSetting range = add(new NumberSetting("range", "Show within", 2000, 100, 10000, 100, " blocks"));
	public final BooleanSetting beams = add(new BooleanSetting("beams", "Beams", true));
	public final BooleanSetting deathMarker = add(new BooleanSetting("death_marker", "Mark where you die", true));

	private final WaypointStore store;
	private boolean deathSaved;

	public WaypointsModule(WaypointStore store) {
		super("waypoints", "Waypoints", "Shows places you saved", Category.WORLD, Icon.MAP_PIN);
		this.store = store;
	}

	/** Saves the place the player is standing at, and makes sure that it shows. */
	public void addHere(LocalPlayer player, String name) {
		store.add(Waypoint.at(name, player.blockPosition(), player.level(), false));
		setEnabled(true);
	}

	/** The waypoints to show right now, in this dimension and in range. */
	public List<Waypoint> shown(LocalPlayer player) {
		return isActive() ? store.here().stream().filter(waypoint -> waypoint.visible() && waypoint.isIn(player.level())
				&& distance(player, waypoint) <= range.get()).toList() : List.of();
	}

	public static double distance(LocalPlayer player, Waypoint waypoint) {
		return player.position().distanceTo(Vec3.atBottomCenterOf(waypoint.pos()));
	}

	@Override
	protected void onTick(LocalPlayer player) {
		deathSaved = false;
	}

	@Override
	protected void onIdleTick(LocalPlayer player) {
		if (isEnabled() && deathMarker.get() && player.isDeadOrDying() && !deathSaved) {
			deathSaved = true;
			store.add(Waypoint.at("Last death", player.blockPosition(), player.level(), true));
		}
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		if (!beams.get()) {
			return;
		}

		// Beyond the render distance the game cuts lines off, so only the label is left there.
		double visibleRange = Minecraft.getInstance().options.getEffectiveRenderDistance() * BLOCKS_PER_CHUNK;

		for (Waypoint waypoint : shown(player)) {
			if (distance(player, waypoint) < visibleRange) {
				Vec3 bottom = Vec3.atBottomCenterOf(waypoint.pos());
				int color = waypoint.death() ? Theme.DANGER : Theme.highlight();
				Gizmos.line(bottom, bottom.add(0, visibleRange, 0), Theme.fade(color, BEAM_ALPHA), BEAM_WIDTH).setAlwaysOnTop();
			}
		}
	}
}
