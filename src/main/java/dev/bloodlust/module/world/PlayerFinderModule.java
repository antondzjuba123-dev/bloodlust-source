package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Keeps track of the closest other player. {@link dev.bloodlust.hud.PlayerFinderHud} points the way to them. */
public final class PlayerFinderModule extends Module {
	private static final float LINE_WIDTH = 2;

	public final BooleanSetting line = add(new BooleanSetting("line", "Draw a line", true));
	public final BooleanSetting outline = add(new BooleanSetting("outline", "Outline through walls", true));
	public final BooleanSetting farAway = add(new BooleanSetting("far_away", "Use the locator bar", true));
	public final BooleanSetting skipTeam = add(new BooleanSetting("skip_team", "Skip teammates", false));

	private @Nullable FoundPlayer closest;

	public PlayerFinderModule() {
		super("player_finder", "Player Finder", "Finds the closest player", Category.WORLD, Icon.FIND_PLAYER);
	}

	/** The closest other player, or null if there is none or the module is not running. */
	public @Nullable FoundPlayer closest() {
		return isActive() ? closest : null;
	}

	public boolean isOutlined(Entity entity) {
		return closest != null && closest.entity() == entity && outline.get() && isActive();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		// Several players can be so far away that nobody knows who is closest. The name keeps the choice steady.
		closest = find(player).values().stream()
				.min(Comparator.<FoundPlayer>comparingDouble(found -> found.distance(player)).thenComparing(FoundPlayer::name))
				.orElse(null);
	}

	private Map<UUID, FoundPlayer> find(LocalPlayer player) {
		Map<UUID, FoundPlayer> found = new HashMap<>();

		if (player.level() instanceof ClientLevel level) {
			for (AbstractClientPlayer other : level.players()) {
				PlayerInfo info = infoOf(player, other.getUUID());

				if (info != null && other.isAlive() && !other.isSpectator()) {
					found.put(other.getUUID(), new FoundPlayer.InView(info, other));
				}
			}
		}

		if (farAway.get()) {
			player.connection.getWaypointManager().forEachWaypoint(player, signal -> signal.id().ifLeft(id -> {
				PlayerInfo info = infoOf(player, id);

				if (info != null) {
					found.putIfAbsent(id, new FoundPlayer.OnLocatorBar(info, signal));
				}
			}));
		}

		return found;
	}

	/** The player list entry of someone to look for. Shopkeepers and the like look like players but are not on it. */
	private @Nullable PlayerInfo infoOf(LocalPlayer player, UUID id) {
		PlayerInfo info = id.equals(player.getUUID()) ? null : player.connection.getPlayerInfo(id);
		boolean teammate = info != null && player.getTeam() != null && player.getTeam() == info.getTeam();
		return teammate && skipTeam.get() ? null : info;
	}

	@Override
	protected void onDeactivate() {
		closest = null;
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		Entity target = closest != null ? closest.entity() : null;

		if (target != null && line.get()) {
			Vec3 start = camera.position().add(new Vec3(camera.forwardVector()));
			Vec3 middle = target.getPosition(partialTick).add(0, target.getBbHeight() / 2, 0);
			Gizmos.line(start, middle, Theme.highlight(), LINE_WIDTH).setAlwaysOnTop();
		}
	}
}
