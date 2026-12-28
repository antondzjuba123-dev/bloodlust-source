package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.SharedValue;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Lets you sink slowly instead of falling. Sneaking drops you like normal. */
public final class GlideModule extends Module {
	private static final double TICKS_PER_SECOND = 20;

	public final NumberSetting speed = add(new NumberSetting("speed", "Sink speed", 2, 0.5, 10, 0.5, " blocks/s"));

	private final FlyModule fly;
	private final SharedValue damage = new SharedValue();

	public GlideModule(FlyModule fly) {
		super("glide", "Glide", "Sink slowly, don't fall", Category.MOVEMENT, Icon.UMBRELLA);
		this.fly = fly;
	}

	/** Safe to call from any thread. The game counts how far you fell, not how fast, so it would still hurt. */
	public boolean blocksFallDamage(Player player) {
		return damage.get(player, 1) == 0;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (player.isShiftKeyDown()) {
			damage.clear();
			return;
		}

		damage.set(player, 0);
		Vec3 motion = player.getDeltaMovement();
		double slowest = -speed.get() / TICKS_PER_SECOND;

		if (motion.y < slowest && !player.onGround() && !fly.isActive() && !player.getAbilities().flying && !player.isInWater()
				&& !player.isInLava() && !player.isFallFlying() && !player.isPassenger()) {
			player.setDeltaMovement(motion.x, slowest, motion.z);
			player.resetFallDistance();
		}
	}

	@Override
	protected void onDeactivate() {
		damage.clear();
	}
}
