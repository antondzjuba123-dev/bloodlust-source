package dev.bloodlust.module.movement;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.UUID;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Free flight with the normal movement keys, plus jump to rise and sneak to sink. It replaces the game's own
 * movement step while active, so it works the same in survival and creative.
 */
public final class FlyModule extends Module {
	private static final double TICKS_PER_SECOND = 20.0;
	private static final double SPRINT_BOOST = 1.5;
	/** How long to keep fall protection after touching down, so the server has seen the landing too. */
	private static final int GROUNDED_TICKS_BEFORE_UNSHIELDED = 10;

	public final NumberSetting speed = add(new NumberSetting("speed", "Flight speed", 12, 1, 50, 1, " blocks/s"));
	public final NumberSetting verticalSpeed =
			add(new NumberSetting("vertical_speed", "Climb speed", 9, 1, 30, 1, " blocks/s"));
	public final NumberSetting smoothness = add(new NumberSetting("smoothness", "Smoothness", 60, 0, 100, 5, "%"));
	public final BooleanSetting safeLanding = add(new BooleanSetting("safe_landing", "Safe landing", true));

	private Vec3 velocity = Vec3.ZERO;
	private int groundedTicks;
	/** Whose fall damage to block. Volatile because the integrated server reads it from its own thread. */
	private volatile @Nullable UUID shieldedPlayer;

	public FlyModule() {
		super("fly", "Fly", "Fly like in Creative", Category.MOVEMENT, Icon.FEATHER);
		setKey(InputConstants.KEY_V);
	}

	/** Moves the player for this tick. Returns false if the game should do its normal movement. */
	public boolean travel(LocalPlayer player) {
		if (!isActive() || player.isPassenger() || player.isSleeping()) {
			return false;
		}

		Vec3 wanted = wantedVelocity(player);
		// 0% reaches full speed instantly, 100% takes about two seconds.
		double response = 1.0 - Math.pow(smoothness.get() / 100.0, 0.5) * 0.93;
		velocity = velocity.lerp(wanted, response);

		if (velocity.lengthSqr() < 1.0E-5) {
			velocity = Vec3.ZERO;
		}

		player.setDeltaMovement(velocity);
		player.move(MoverType.SELF, velocity);
		velocity = player.getDeltaMovement(); // Walls and floors stop the part of the movement they blocked.
		return true;
	}

	private Vec3 wantedVelocity(LocalPlayer player) {
		Input keys = player.input.keyPresses;
		double forward = axis(keys.forward(), keys.backward());
		double left = axis(keys.left(), keys.right());
		double length = Math.hypot(forward, left);
		double x = 0;
		double z = 0;

		if (length > 0) {
			double scale = speed.get() / TICKS_PER_SECOND / length * (keys.sprint() ? SPRINT_BOOST : 1.0);
			double yaw = Math.toRadians(player.getYRot());
			x = (-Math.sin(yaw) * forward + Math.cos(yaw) * left) * scale;
			z = (Math.cos(yaw) * forward + Math.sin(yaw) * left) * scale;
		}

		return new Vec3(x, axis(keys.jump(), keys.shift()) * verticalSpeed.get() / TICKS_PER_SECOND, z);
	}

	private static double axis(boolean positive, boolean negative) {
		return (positive ? 1 : 0) - (negative ? 1 : 0);
	}

	/** Safe to call from any thread. */
	public boolean blocksFallDamage(Player player) {
		return player.getUUID().equals(shieldedPlayer);
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		velocity = player.getDeltaMovement();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		shieldedPlayer = safeLanding.get() ? player.getUUID() : null;
		groundedTicks = 0;
	}

	@Override
	protected void onIdleTick(LocalPlayer player) {
		if (shieldedPlayer == null) {
			return;
		}

		boolean landed = player.onGround() || player.isInWater() || player.onClimbable() || !player.isAlive();
		groundedTicks = landed ? groundedTicks + 1 : 0;

		if (groundedTicks > GROUNDED_TICKS_BEFORE_UNSHIELDED) {
			shieldedPlayer = null;
		}
	}

	@Override
	protected void onWorldLeft() {
		shieldedPlayer = null;
		velocity = Vec3.ZERO;
	}
}
