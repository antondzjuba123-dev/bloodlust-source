package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.KillTracker;
import dev.bloodlust.module.Module;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/** A panel with what you did since you switched it on: time, kills, deaths and distance. Starts over with the game. */
public final class SessionStatsModule extends Module implements FactSource {
	private static final int TICKS_PER_SECOND = 20;
	private static final double METRES_PER_KILOMETRE = 1000;
	/** Nobody moves this far in one tick, so it was a teleport. */
	private static final double TELEPORT = 10;

	private final KillTracker kills;
	private int ticks;
	private int players;
	private int mobs;
	private int deaths;
	private double distance;
	private boolean dead;

	public SessionStatsModule(KillTracker kills) {
		super("session_stats", "Session Stats", "Kills, deaths and time", Category.VISUALS, Icon.CHART);
		this.kills = kills;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		ticks++;
		dead = false;
		long playersNow = kills.justDied().stream().filter(Player.class::isInstance).count();
		players += (int) playersNow;
		mobs += kills.justDied().size() - (int) playersNow;
		double moved = Math.hypot(player.getX() - player.xo, player.getZ() - player.zo);
		distance += moved < TELEPORT ? moved : 0;
	}

	@Override
	protected void onIdleTick(LocalPlayer player) {
		if (isEnabled() && player.isDeadOrDying() && !dead) {
			dead = true;
			deaths++;
		}

		if (!isEnabled()) {
			reset();
		}
	}

	private void reset() {
		ticks = 0;
		players = 0;
		mobs = 0;
		deaths = 0;
		distance = 0;
		dead = false;
	}

	@Override
	public List<Fact> facts() {
		int seconds = ticks / TICKS_PER_SECOND;
		return List.of(
				new Fact("Played", String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)),
				new Fact("Players beaten", Integer.toString(players)),
				new Fact("Mobs killed", Integer.toString(mobs)),
				new Fact("Deaths", Integer.toString(deaths)),
				new Fact("Distance", distance < METRES_PER_KILOMETRE ? Math.round(distance) + " m"
						: String.format(Locale.ROOT, "%.1f km", distance / METRES_PER_KILOMETRE)));
	}
}
