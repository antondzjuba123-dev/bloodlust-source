package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Lets you steer in the air as well as on the ground, without losing speed in turns. */
public final class StrafeModule extends Module {
	private static final double TICKS_PER_SECOND = 20;

	public final NumberSetting speed = add(new NumberSetting("speed", "At least", 5, 2, 12, 0.5, " blocks/s"));

	private final FlyModule fly;

	public StrafeModule(FlyModule fly) {
		super("strafe", "Strafe", "Steer freely in the air", Category.MOVEMENT, Icon.SIDEWAYS);
		this.fly = fly;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (player.onGround() || fly.isActive() || player.getAbilities().flying || player.isInWater() || player.isInLava()
				|| player.onClimbable() || player.isPassenger() || player.isFallFlying()
				|| !MoveKeys.isMoving(player.input.keyPresses)) {
			return;
		}

		Vec3 motion = player.getDeltaMovement();
		double kept = Math.max(motion.horizontalDistance(), speed.get() / TICKS_PER_SECOND);
		Vec3 steered = MoveKeys.heading(player, player.input.keyPresses).scale(kept);
		player.setDeltaMovement(steered.x, motion.y, steered.z);
	}
}
