package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;

/** Moves at the same speed in water as you choose, and can jump out of it like a dolphin. */
public final class FastSwimModule extends Module {
	private static final double TICKS_PER_SECOND = 20;
	/** Share of the remaining difference to close every tick. */
	private static final double RESPONSE = 0.3;

	public final NumberSetting speed = add(new NumberSetting("speed", "Swim speed", 8, 3, 25, 1, " blocks/s"));
	public final BooleanSetting lava = add(new BooleanSetting("lava", "In lava too", false));
	public final BooleanSetting leap = add(new BooleanSetting("leap", "Leap out when you hold jump", false));
	public final NumberSetting leapStrength = add(new NumberSetting("leap_strength", "Leap", 0.7, 0.4, 1.5, 0.1, ""));

	private final FlyModule fly;

	public FastSwimModule(FlyModule fly) {
		super("fast_swim", "Fast Swim", "Swim faster and leap out", Category.MOVEMENT, Icon.SWIM);
		alsoKnownAs("Dolphin");
		leapStrength.showWhen(leap::get);
		this.fly = fly;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		boolean inFluid = player.isInWater() || lava.get() && player.isInLava();

		if (!inFluid || fly.isActive() || player.getAbilities().flying || player.isPassenger()) {
			return;
		}

		Input keys = player.input.keyPresses;
		Vec3 motion = player.getDeltaMovement();

		if (leap.get() && keys.jump() && player.isInWater() && !player.isUnderWater()) {
			player.setDeltaMovement(motion.x, leapStrength.get(), motion.z);
			return;
		}

		double perTick = speed.get() / TICKS_PER_SECOND;

		if (player.isSwimming() && keys.forward()) {
			player.setDeltaMovement(motion.lerp(player.getLookAngle().scale(perTick), RESPONSE));
		} else if (MoveKeys.isMoving(keys)) {
			Vec3 goal = MoveKeys.heading(player, keys).scale(perTick);
			player.setDeltaMovement(motion.lerp(new Vec3(goal.x, motion.y, goal.z), RESPONSE));
		}
	}
}
