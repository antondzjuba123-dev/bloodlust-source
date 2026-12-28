package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Climbs any wall you walk into, as if it had a ladder. Sneaking holds on to it. */
public final class SpiderModule extends Module {
	private static final double TICKS_PER_SECOND = 20;

	public final NumberSetting speed = add(new NumberSetting("speed", "Climb speed", 4, 1, 12, 0.5, " blocks/s"));

	private final FlyModule fly;

	public SpiderModule(FlyModule fly) {
		super("spider", "Spider", "Climb up any wall", Category.MOVEMENT, Icon.BUG);
		alsoKnownAs("WallClimb");
		this.fly = fly;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (!player.horizontalCollision || !MoveKeys.isMoving(player.input.keyPresses) || fly.isActive()
				|| player.getAbilities().flying || player.isInWater() || player.isPassenger() || player.isFallFlying()) {
			return;
		}

		Vec3 motion = player.getDeltaMovement();
		double climb = player.isShiftKeyDown() ? 0 : speed.get() / TICKS_PER_SECOND;

		if (motion.y < climb) {
			player.setDeltaMovement(motion.x, climb, motion.z);
			player.resetFallDistance();
		}
	}
}
