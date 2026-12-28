package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.Shot;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws the path of an arrow, pearl, potion and the like before you let go, and marks where it lands. */
public final class TrajectoriesModule extends Module {
	private static final int MAX_TICKS = 300;
	private static final float LINE_WIDTH = 3;
	private static final float HIT_MARGIN = 0.3F;
	private static final double MARK_SIZE = 0.25;
	private static final double MARK_LIFT = 0.02;
	private static final int FILL_ALPHA = 0x60;
	/** The line starts near the hand instead of inside your head, and joins the real path after this many blocks. */
	private static final double HAND_BLEND = 8;

	public TrajectoriesModule() {
		super("trajectories", "Trajectories", "Shows where shots land", Category.VISUALS, Icon.CURVE);
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		for (InteractionHand hand : InteractionHand.values()) {
			Shot shot = Shot.of(player, player.getItemInHand(hand));

			if (shot != null) {
				Path path = follow(player, shot, partialTick);
				drawLine(player, path.points, hand == InteractionHand.MAIN_HAND ? 1 : -1, partialTick);
				drawEnd(path.end);
				return;
			}
		}
	}

	/** Where a shot from this player would end: a block, an entity, or null if it flies too far to tell. */
	public @Nullable HitResult predict(LocalPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			Shot shot = Shot.of(player, player.getItemInHand(hand));

			if (shot != null) {
				return follow(player, shot, 1).end;
			}
		}

		return null;
	}

	private static Path follow(LocalPlayer player, Shot shot, float partialTick) {
		Level level = player.level();
		Vec3 position = player.getEyePosition(partialTick).subtract(0, Shot.BELOW_EYES, 0);
		Vec3 velocity = shot.start(player, player.getViewYRot(partialTick), player.getViewXRot(partialTick));
		List<Vec3> points = new ArrayList<>(List.of(position));
		List<Entity> targets = targets(player);

		for (int tick = 0; tick < MAX_TICKS && position.y > level.getMinY() - 16; tick++) {
			boolean inWater = level.getFluidState(BlockPos.containing(position)).is(FluidTags.WATER);
			velocity = shot.beforeMove(velocity, inWater);
			Vec3 next = position.add(velocity);
			HitResult hit = hitBetween(player, targets, position, next);

			if (hit != null) {
				points.add(hit.getLocation());
				return new Path(points, hit);
			}

			points.add(next);
			position = next;
			velocity = shot.afterMove(velocity, inWater);
		}

		return new Path(points, null);
	}

	/** Everything the shot could hit. Asking the world for them at every step of the way takes much longer. */
	private static List<Entity> targets(LocalPlayer player) {
		List<Entity> targets = new ArrayList<>();

		if (player.level() instanceof ClientLevel level) {
			for (Entity entity : level.entitiesForRendering()) {
				if (canHit(player, entity)) {
					targets.add(entity);
				}
			}

			for (Entity part : level.dragonParts()) {
				if (canHit(player, part)) {
					targets.add(part);
				}
			}
		}

		return targets;
	}

	private static @Nullable HitResult hitBetween(LocalPlayer player, List<Entity> targets, Vec3 from, Vec3 to) {
		BlockHitResult block = player.level().clip(
				new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		Vec3 end = block.getType() == HitResult.Type.MISS ? to : block.getLocation();
		EntityHitResult entity = firstHit(targets, from, end);

		if (entity != null) {
			return entity;
		}

		return block.getType() == HitResult.Type.MISS ? null : block;
	}

	/** The same as the game's ProjectileUtil.getEntityHitResult, with the targets already known. */
	private static @Nullable EntityHitResult firstHit(List<Entity> targets, Vec3 from, Vec3 to) {
		AABB path = new AABB(from, to).inflate(1);
		Entity closest = null;
		Vec3 where = null;
		double nearest = Double.MAX_VALUE;

		for (Entity target : targets) {
			if (!target.getBoundingBox().intersects(path)) {
				continue;
			}

			Optional<Vec3> hit = target.getBoundingBox().inflate(HIT_MARGIN).clip(from, to);

			if (hit.isPresent() && from.distanceToSqr(hit.get()) < nearest) {
				closest = target;
				where = hit.get();
				nearest = from.distanceToSqr(where);
			}
		}

		return closest == null ? null : new EntityHitResult(closest, where);
	}

	private static boolean canHit(LocalPlayer player, Entity target) {
		return target != player && target.isAlive() && target.isPickable() && !target.isSpectator()
				&& !target.isPassengerOfSameVehicle(player);
	}

	private static void drawLine(LocalPlayer player, List<Vec3> points, int side, float partialTick) {
		double yaw = Math.toRadians(player.getViewYRot(partialTick));
		Vec3 hand = new Vec3(-Math.cos(yaw) * 0.3 * side, -0.15, -Math.sin(yaw) * 0.3 * side);
		Vec3 start = points.getFirst();
		Vec3 previous = start.add(hand);

		for (int i = 1; i < points.size(); i++) {
			Vec3 point = points.get(i);
			double blend = Math.max(0, 1 - point.distanceTo(start) / HAND_BLEND);
			Vec3 shown = i == points.size() - 1 ? point : point.add(hand.scale(blend));
			Gizmos.line(previous, shown, Theme.accent((float) i / points.size()), LINE_WIDTH);
			previous = shown;
		}
	}

	private static void drawEnd(@Nullable HitResult end) {
		int color = Theme.highlight();
		GizmoStyle style = GizmoStyle.strokeAndFill(color, 2, FILL_ALPHA << 24 | color & 0xFFFFFF);

		if (end instanceof EntityHitResult hit) {
			Gizmos.cuboid(hit.getEntity().getBoundingBox(), style).setAlwaysOnTop();
		} else if (end instanceof BlockHitResult hit) {
			Direction face = hit.getDirection();
			Vec3 outward = Vec3.atLowerCornerOf(face.getUnitVec3i());
			Vec3 center = hit.getLocation().add(outward.scale(MARK_LIFT));
			Vec3 reach = new Vec3(1 - Math.abs(outward.x), 1 - Math.abs(outward.y), 1 - Math.abs(outward.z)).scale(MARK_SIZE);
			Gizmos.rect(center.subtract(reach), center.add(reach), face, style).setAlwaysOnTop();
		}
	}

	private record Path(List<Vec3> points, @Nullable HitResult end) {
	}
}
