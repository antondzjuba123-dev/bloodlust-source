package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Keeps your speed and your direction on ice and slime, so you don't slide around. Letting go of the keys still slides. */
public final class IceSpeedModule extends Module {
	private static final double TICKS_PER_SECOND = 20;
	/** Normal blocks have 0.6. Slime has 0.8 and ice 0.98. */
	private static final float NORMAL_FRICTION = 0.6F;

	public final NumberSetting speed = add(new NumberSetting("speed", "Speed to keep", 5, 2, 12, 0.5, " blocks/s"));

	private final FlyModule fly;

	public IceSpeedModule(FlyModule fly) {
		super("ice_speed", "Ice Speed", "No sliding while you walk on ice", Category.MOVEMENT, Icon.GAUGE);
		this.fly = fly;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (!player.onGround() || !MoveKeys.isMoving(player.input.keyPresses) || player.isShiftKeyDown()
				|| player.hurtTime > 0 || fly.isActive() || player.getAbilities().flying || player.isInWater()
				|| player.isInLava() || player.isPassenger() || player.isFallFlying() || !isSlippery(player)) {
			return;
		}

		Vec3 steered = MoveKeys.heading(player, player.input.keyPresses).scale(speed.get() / TICKS_PER_SECOND);
		player.setDeltaMovement(steered.x, player.getDeltaMovement().y, steered.z);
	}

	private static boolean isSlippery(LocalPlayer player) {
		BlockState below = player.level().getBlockState(player.getBlockPosBelowThatAffectsMyMovement());
		return below.getBlock().getFriction() > NORMAL_FRICTION;
	}
}
