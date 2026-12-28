package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

/** Falls faster once you are over a drop, so you land sooner. It does not soften the landing: pair it with No Fall. */
public final class FastFallModule extends Module {
	private static final double TICKS_PER_SECOND = 20;
	/** How much faster you fall every tick until the chosen speed is reached. */
	private static final double EXTRA_PULL = 0.3;

	public final NumberSetting speed = add(new NumberSetting("speed", "Fall speed", 40, 15, 80, 5, " blocks/s"));
	public final NumberSetting height = add(new NumberSetting("height", "Start after falling", 3, 1, 30, 1, " blocks"));

	private final FlyModule fly;
	private final GlideModule glide;

	public FastFallModule(FlyModule fly, GlideModule glide) {
		super("fast_fall", "Fast Fall", "Fall down faster", Category.MOVEMENT, Icon.FALL);
		this.fly = fly;
		this.glide = glide;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Vec3 motion = player.getDeltaMovement();
		double fastest = -speed.get() / TICKS_PER_SECOND;

		if (player.onGround() || motion.y <= fastest || player.fallDistance < height.get() || fly.isActive()
				|| glide.isActive() || player.getAbilities().flying || player.isInWater() || player.isInLava()
				|| player.onClimbable() || player.isPassenger() || player.isFallFlying()
				|| player.hasEffect(MobEffects.SLOW_FALLING) || player.hasEffect(MobEffects.LEVITATION)) {
			return;
		}

		player.setDeltaMovement(motion.x, Math.max(fastest, motion.y - EXTRA_PULL), motion.z);
	}
}
