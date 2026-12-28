package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.Shot;
import dev.bloodlust.module.online.AlertSound;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Warns when somebody throws an ender pearl near you, and marks the place where it will land. */
public final class PearlNotifierModule extends Module {
	/** Pearls fall like other thrown things: 1.5 blocks per tick at first and 0.03 of gravity. */
	private static final Shot FLIGHT = new Shot(1.5, 0, 0.03, 0.8, false);
	private static final int MAX_TICKS = 150;
	private static final int TICKS_BETWEEN_PREDICTIONS = 5;
	private static final double MARK_SIZE = 0.35;
	private static final float LINE_WIDTH = 2;
	private static final int FILL_ALPHA = 0x60;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 40, 8, 100, 4, " blocks"));
	public final BooleanSetting landingOnly = add(new BooleanSetting("landing_only", "Only if it lands near you", false));
	public final BooleanSetting marker = add(new BooleanSetting("marker", "Mark where it lands", true));
	public final BooleanSetting sound = add(new BooleanSetting("sound", "Play a sound", true));

	private static final class Flight {
		final String thrower;
		/** Where it will land, or null if that is too far away to tell. */
		@Nullable Vec3 landing;
		List<Vec3> path = List.of();
		boolean warned;
		int age;

		Flight(String thrower) {
			this.thrower = thrower;
		}
	}

	private final Map<Integer, Flight> flights = new HashMap<>();

	public PearlNotifierModule() {
		super("pearl_notifier", "Pearl Notifier", "Warns about thrown pearls", Category.VISUALS, Icon.ORBIT);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (!(player.level() instanceof ClientLevel level)) {
			return;
		}

		Set<Integer> seen = new HashSet<>();

		for (Entity entity : level.entitiesForRendering()) {
			if (entity instanceof ThrownEnderpearl pearl && pearl.getOwner() != player) {
				seen.add(pearl.getId());
				Flight flight = flights.computeIfAbsent(pearl.getId(), id -> new Flight(pearl.getOwner() == null
						? "Somebody" : pearl.getOwner().getName().getString()));

				if (flight.age++ % TICKS_BETWEEN_PREDICTIONS == 0) {
					predict(level, pearl, flight);
				}

				if (!flight.warned && isNear(player, pearl, flight)) {
					flight.warned = true;
					warn(player, pearl, flight);
				}
			}
		}

		flights.keySet().retainAll(seen);
	}

	private boolean isNear(LocalPlayer player, ThrownEnderpearl pearl, Flight flight) {
		Vec3 where = landingOnly.get() ? flight.landing : pearl.position();
		return where != null && where.distanceTo(player.position()) <= range.get();
	}

	private void warn(LocalPlayer player, ThrownEnderpearl pearl, Flight flight) {
		Vec3 landing = flight.landing;
		String detail = landing == null ? Math.round(pearl.distanceTo(player)) + " blocks from you"
				: "lands " + Math.round(landing.distanceTo(player.position())) + " blocks from you";
		Bloodlust.toasts().warn(flight.thrower + " threw a pearl", detail);

		if (sound.get()) {
			AlertSound.BELL.play();
		}
	}

	/** Follows the pearl from where it is now until it hits something, the same way the game moves it. */
	private static void predict(ClientLevel level, ThrownEnderpearl pearl, Flight flight) {
		Vec3 position = pearl.position();
		Vec3 velocity = pearl.getDeltaMovement();
		List<Vec3> path = new ArrayList<>(List.of(position));
		flight.landing = null;

		for (int tick = 0; tick < MAX_TICKS && position.y > level.getMinY() - 16; tick++) {
			boolean inWater = level.getFluidState(BlockPos.containing(position)).is(FluidTags.WATER);
			velocity = FLIGHT.beforeMove(velocity, inWater);
			Vec3 next = position.add(velocity);
			BlockHitResult hit = level.clip(new ClipContext(position, next, ClipContext.Block.COLLIDER,
					ClipContext.Fluid.NONE, pearl));

			if (hit.getType() != HitResult.Type.MISS) {
				path.add(hit.getLocation());
				flight.landing = hit.getLocation();
				break;
			}

			path.add(next);
			position = next;
			velocity = FLIGHT.afterMove(velocity, inWater);
		}

		flight.path = path;
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		if (!marker.get()) {
			return;
		}

		int color = Theme.WARNING;

		for (Flight flight : flights.values()) {
			Vec3 landing = flight.landing;

			if (landing == null || flight.path.size() < 2) {
				continue;
			}

			for (int i = 1; i < flight.path.size(); i++) {
				Gizmos.line(flight.path.get(i - 1), flight.path.get(i), color, LINE_WIDTH);
			}

			Gizmos.cuboid(new AABB(landing.subtract(MARK_SIZE, MARK_SIZE, MARK_SIZE), landing.add(MARK_SIZE, MARK_SIZE, MARK_SIZE)),
					GizmoStyle.strokeAndFill(color, 2, FILL_ALPHA << 24 | color & 0xFFFFFF)).setAlwaysOnTop();
		}
	}

	@Override
	protected void onDeactivate() {
		flights.clear();
	}

	@Override
	protected void onWorldLeft() {
		flights.clear();
	}
}
