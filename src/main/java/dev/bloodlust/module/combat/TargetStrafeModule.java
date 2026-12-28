package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Aiming;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Walks in circles around Auto Target's target. Turns around at walls and edges. */
public final class TargetStrafeModule extends Module {
	private static final double DEEPEST_STEP = 3;
	private static final double LOOK_AHEAD = 0.6;
	private static final int TICKS_BETWEEN_TURNS = 8;
	/** A key is pressed if it helps by at least this much, which makes eight directions. */
	private static final double KEY_THRESHOLD = 0.38;

	public final NumberSetting distance = add(new NumberSetting("distance", "Distance", 2.5, 1, 6, 0.5, " blocks"));
	public final NumberSetting range = add(new NumberSetting("range", "Start within", 6, 2, 16, 1, " blocks"));
	public final BooleanSetting forwardOnly = add(new BooleanSetting("forward_only", "Only while walking forward", true));

	private final AutoTargetModule autoTarget;
	private int side = 1;
	private int sinceTurn;

	public TargetStrafeModule(AutoTargetModule autoTarget) {
		super("target_strafe", "Target Strafe", "Circles the Auto Target", Category.COMBAT, Icon.ORBIT);
		this.autoTarget = autoTarget;
	}

	/** Swaps the keys the player presses for the ones that lead around the target. */
	public Input apply(Input keys) {
		LocalPlayer player = Minecraft.getInstance().player;
		LivingEntity target = autoTarget.target();

		if (!isActive() || player == null || target == null || forwardOnly.get() && !keys.forward()
				|| player.distanceTo(target) > range.get()) {
			return keys;
		}

		Vec3 goal = direction(player, target);

		if (++sinceTurn > TICKS_BETWEEN_TURNS && (player.horizontalCollision || isAtEdge(player, goal))) {
			side = -side;
			sinceTurn = 0;
			goal = direction(player, target);
		}

		double turn = Math.toRadians(Mth.wrapDegrees(Aiming.yawTo(goal) - player.getYRot()));
		double ahead = Math.cos(turn);
		double right = Math.sin(turn);
		return new Input(ahead > KEY_THRESHOLD, ahead < -KEY_THRESHOLD, right < -KEY_THRESHOLD, right > KEY_THRESHOLD,
				keys.jump(), keys.shift(), keys.sprint());
	}

	/** Sideways around the target, and a bit towards it or away from it to keep the distance. */
	private Vec3 direction(LocalPlayer player, LivingEntity target) {
		Vec3 away = player.position().subtract(target.position()).multiply(1, 0, 1);
		Vec3 outwards = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
		Vec3 around = new Vec3(-outwards.z * side, 0, outwards.x * side);
		return around.add(outwards.scale(Math.clamp(distance.get() - away.length(), -1, 1))).normalize();
	}

	private static boolean isAtEdge(LocalPlayer player, Vec3 direction) {
		AABB next = player.getBoundingBox().move(direction.scale(LOOK_AHEAD)).expandTowards(0, -DEEPEST_STEP, 0);
		return player.onGround() && player.level().noCollision(player, next);
	}
}
