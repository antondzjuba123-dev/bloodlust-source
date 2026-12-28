package dev.bloodlust.module.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Flies the camera around while the player stays where they are. It always starts switched off: leaving the world,
 * dying or changing dimension ends it.
 */
public final class FreecamModule extends Module {
	private static final double TICKS_PER_SECOND = 20;
	private static final double SPRINT_BOOST = 2;
	private static final double RESPONSE = 0.5;
	/** The same factor the game uses to turn mouse movement into degrees. */
	private static final float DEGREES_PER_UNIT = 0.15F;

	public final NumberSetting speed = add(new NumberSetting("speed", "Camera speed", 12, 2, 60, 1, " blocks/s"));
	public final BooleanSetting stopWhenHurt = add(new BooleanSetting("stop_when_hurt", "Stop when hurt", true));

	private @Nullable Level level;
	private Input keys = Input.EMPTY;
	private Vec3 position = Vec3.ZERO;
	private Vec3 previous = Vec3.ZERO;
	private Vec3 velocity = Vec3.ZERO;
	private float yaw;
	private float pitch;
	private float health;

	public FreecamModule() {
		super("freecam", "Freecam", "Fly just the camera", Category.VISUALS, Icon.VIDEO);
		setKey(InputConstants.KEY_B);
	}

	/** Takes over the movement keys. Returns false if the player should get them. */
	public boolean steer(Input pressed) {
		if (!isActive()) {
			return false;
		}

		keys = pressed;
		return true;
	}

	/** Takes over the mouse. Returns false if the player should turn. */
	public boolean turn(double x, double y) {
		if (!isActive()) {
			return false;
		}

		yaw += (float) x * DEGREES_PER_UNIT;
		pitch = Math.clamp(pitch + (float) y * DEGREES_PER_UNIT, -90, 90);
		return true;
	}

	public Vec3 position(float partialTick) {
		return previous.lerp(position, partialTick);
	}

	public float yaw() {
		return yaw;
	}

	public float pitch() {
		return pitch;
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		level = player.level();
		position = player.getEyePosition();
		previous = position;
		velocity = Vec3.ZERO;
		keys = Input.EMPTY;
		yaw = player.getYRot();
		pitch = player.getXRot();
		health = player.getHealth();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		boolean hurt = player.getHealth() < health;
		health = player.getHealth();

		if (player.level() != level || hurt && stopWhenHurt.get()) {
			setEnabled(false);
			return;
		}

		velocity = velocity.lerp(wantedVelocity(), RESPONSE);
		previous = position;
		position = position.add(velocity);
	}

	private Vec3 wantedVelocity() {
		double forward = axis(keys.forward(), keys.backward());
		double left = axis(keys.left(), keys.right());
		double up = axis(keys.jump(), keys.shift());
		double angle = Math.toRadians(yaw);
		Vec3 direction = new Vec3(-Math.sin(angle) * forward + Math.cos(angle) * left, up,
				Math.cos(angle) * forward + Math.sin(angle) * left);
		return direction.normalize().scale(speed.get() / TICKS_PER_SECOND * (keys.sprint() ? SPRINT_BOOST : 1));
	}

	private static double axis(boolean positive, boolean negative) {
		return (positive ? 1 : 0) - (negative ? 1 : 0);
	}

	@Override
	protected void onDeactivate() {
		level = null;
		keys = Input.EMPTY;
		setEnabled(false);
	}

	@Override
	protected void onWorldLeft() {
		setEnabled(false);
	}
}
