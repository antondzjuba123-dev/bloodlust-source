package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.movement.FlyModule;
import net.minecraft.client.player.LocalPlayer;

/** Makes Kill Aura and Trigger Bot jump and hit on the way down, which deals half as much damage again. */
public final class CriticalsModule extends Module {
	private static final int TICKS_TO_REMEMBER = 3;

	private final FlyModule fly;
	private int waiting;

	public CriticalsModule(FlyModule fly) {
		super("criticals", "Criticals", "Jumps for critical hits", Category.COMBAT, Icon.SPARKLES);
		this.fly = fly;
	}

	/** Called when a hit is ready. Returns true if it should wait for a better moment. */
	boolean holdsBack(LocalPlayer player) {
		if (!isActive() || fly.isActive() || player.getAbilities().flying || player.isInWater() || player.isInLava()
				|| player.onClimbable() || player.isPassenger() || player.isFallFlying()) {
			return false;
		}

		// A hit while sprinting is never critical.
		waiting = TICKS_TO_REMEMBER;
		boolean wasSprinting = player.isSprinting();
		player.setSprinting(false);

		if (player.onGround()) {
			player.jumpFromGround();
			return true;
		}

		return wasSprinting || player.fallDistance <= 0;
	}

	/** Whether sprinting has to wait until the hit has landed. */
	public boolean blocksSprinting() {
		return waiting > 0 && isActive();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		waiting = Math.max(0, waiting - 1);
	}

	@Override
	protected void onDeactivate() {
		waiting = 0;
	}
}
