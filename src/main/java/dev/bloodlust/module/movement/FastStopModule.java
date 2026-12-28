package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.player.LocalPlayer;

/** Stops you the moment you let go of the keys, also on ice. Being hit still pushes you. */
public final class FastStopModule extends Module {
	public final BooleanSetting air = add(new BooleanSetting("air", "In the air too", false));

	private final FlyModule fly;

	public FastStopModule(FlyModule fly) {
		super("fast_stop", "Fast Stop", "No sliding when you stop", Category.MOVEMENT, Icon.STOP);
		this.fly = fly;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (MoveKeys.isMoving(player.input.keyPresses) || !player.onGround() && !air.get() || player.hurtTime > 0
				|| fly.isActive() || player.getAbilities().flying || player.isInWater() || player.isInLava()
				|| player.isPassenger() || player.isFallFlying()) {
			return;
		}

		player.setDeltaMovement(0, player.getDeltaMovement().y, 0);
	}
}
