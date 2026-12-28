package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.Shot;
import dev.bloodlust.module.visuals.FreecamModule;
import dev.bloodlust.setting.NumberSetting;
import java.util.Comparator;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Turns you towards a target while you draw a bow or hold a trident back. It aims high enough for the arrow to come down
 * on the target, and ahead of targets that move. Letting go is up to you.
 */
public final class BowAimModule extends Module {
	private static final int MAX_FLIGHT_TICKS = 100;
	private static final int CORRECTIONS = 12;
	private static final double CLOSE_ENOUGH = 0.2;
	/** Share of the target's height to aim at. */
	private static final double AIM_HEIGHT = 0.6;
	/** The view follows the target completely after this many ticks, so that it doesn't jump there. */
	private static final float TICKS_TO_TURN = 8;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 40, 10, 80, 5, " blocks"));
	public final NumberSetting cone = add(new NumberSetting("cone", "Aim within", 60, 10, 180, 10, "° of your view"));
	public final TargetRules rules = new TargetRules();

	private final FreecamModule freecam;
	private @Nullable LivingEntity target;
	private int ticksOnTarget;

	public BowAimModule(FreecamModule freecam) {
		super("bow_aim", "Bow Aim", "Aims your bow for you", Category.COMBAT, Icon.BOW);
		this.freecam = freecam;
		alsoKnownAs("BowAimbot", "ProjectileAim");
		add(rules.kinds);
		add(rules.needsSight);
		add(rules.spareNamed);
	}

	public boolean isAimingAt(Entity entity) {
		return entity == target && isActive();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Shot shot = player.isUsingItem() && !freecam.isActive() ? Shot.of(player, player.getUseItem()) : null;

		if (shot == null) {
			forget();
			return;
		}

		if (target == null || !rules.accepts(player, target, range.get())) {
			forget();
			target = closestToCrosshair(player);
		}

		if (target != null) {
			ticksOnTarget++;
			turnTowards(player, aim(player, shot, target));
		}
	}

	private @Nullable LivingEntity closestToCrosshair(LocalPlayer player) {
		return rules.find(player, range.get(), Comparator.comparingDouble(entity -> angleTo(player, entity)))
				.filter(entity -> angleTo(player, entity) <= cone.get() / 2).orElse(null);
	}

	/** Degrees between where the player looks and the middle of an entity. */
	private static double angleTo(LocalPlayer player, LivingEntity entity) {
		Vec3 direction = entity.getBoundingBox().getCenter().subtract(player.getEyePosition()).normalize();
		return Math.toDegrees(Math.acos(Math.clamp(direction.dot(player.getLookAngle()), -1, 1)));
	}

	private void turnTowards(LocalPlayer player, Aim aim) {
		float share = Math.min(1, ticksOnTarget / TICKS_TO_TURN);
		player.setYRot(player.getYRot() + Mth.wrapDegrees(aim.yaw - player.getYRot()) * share);
		player.setXRot(player.getXRot() + (aim.pitch - player.getXRot()) * share);
	}

	/**
	 * There is no neat formula for a path with drag. So it tries the direct way, looks how far that is off, and corrects
	 * the aim by as much. Without a path that hits, such as with a bow that is barely drawn, it looks at the target.
	 */
	private static Aim aim(LocalPlayer player, Shot shot, LivingEntity target) {
		Vec3 start = player.getEyePosition().subtract(0, Shot.BELOW_EYES, 0);
		Vec3 goal = target.position().add(0, target.getBbHeight() * AIM_HEIGHT, 0).subtract(start);
		Vec3 movement = new Vec3(target.getX() - target.xo, 0, target.getZ() - target.zo);
		Aim direct = Aim.towards(goal);
		Aim aim = direct;

		for (int i = 0; i < CORRECTIONS; i++) {
			Flight flight = fly(player, shot, start, aim, goal, movement);

			if (flight == null) {
				return direct;
			}

			if (flight.arrow.distanceTo(flight.goal) < CLOSE_ENOUGH) {
				return aim;
			}

			Aim wanted = Aim.towards(flight.goal);
			Aim reached = Aim.towards(flight.arrow);
			aim = new Aim(aim.yaw + Mth.wrapDegrees(wanted.yaw - reached.yaw),
					Math.clamp(aim.pitch + wanted.pitch - reached.pitch, -90, 90));
		}

		return direct;
	}

	/** Where the arrow is once it has flown as far as the target is away, or null if it never gets there. */
	private static @Nullable Flight fly(LocalPlayer player, Shot shot, Vec3 start, Aim aim, Vec3 goal, Vec3 movement) {
		Vec3 position = Vec3.ZERO;
		Vec3 velocity = shot.start(player, aim.yaw, aim.pitch);

		for (int tick = 0; tick < MAX_FLIGHT_TICKS; tick++) {
			boolean inWater = player.level().getFluidState(BlockPos.containing(start.add(position))).is(FluidTags.WATER);
			velocity = shot.beforeMove(velocity, inWater);
			Vec3 next = position.add(velocity);
			Vec3 goalThen = goal.add(movement.scale(tick + 1));
			double before = position.horizontalDistance();
			double after = next.horizontalDistance();

			if (after >= goalThen.horizontalDistance()) {
				double share = after > before ? (goalThen.horizontalDistance() - before) / (after - before) : 1;
				return new Flight(position.lerp(next, Math.clamp(share, 0, 1)), goalThen);
			}

			position = next;
			velocity = shot.afterMove(velocity, inWater);
		}

		return null;
	}

	private void forget() {
		target = null;
		ticksOnTarget = 0;
	}

	@Override
	protected void onDeactivate() {
		forget();
	}

	private record Aim(float yaw, float pitch) {
		static Aim towards(Vec3 direction) {
			return new Aim((float) Math.toDegrees(Math.atan2(-direction.x, direction.z)),
					(float) -Math.toDegrees(Math.atan2(direction.y, direction.horizontalDistance())));
		}
	}

	private record Flight(Vec3 arrow, Vec3 goal) {
	}
}
