package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;

/**
 * Multiplies walking and sprinting acceleration. Friction still applies, so starting, stopping and turning feel
 * like normal movement, only faster. The field of view does not change.
 */
public final class SpeedModule extends Module {
	/** Share of the remaining difference to close every tick. Reaches 95% of a change in about half a second. */
	private static final float EASING = 0.25F;

	public final NumberSetting multiplier = add(new NumberSetting("multiplier", "Speed", 1.6, 1, 5, 0.1, "x"));

	private float current = 1.0F;

	public SpeedModule() {
		super("speed", "Speed", "Walk and sprint faster", Category.MOVEMENT, Icon.GAUGE);
	}

	/** Scales one tick's acceleration for the local player. */
	public float apply(LocalPlayer player, float acceleration) {
		if (current == 1.0F || player.getAbilities().flying) {
			return acceleration;
		}

		return acceleration * current;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		easeTowards(multiplier.get().floatValue());
	}

	@Override
	protected void onIdleTick(LocalPlayer player) {
		easeTowards(1.0F);
	}

	@Override
	protected void onWorldLeft() {
		current = 1.0F;
	}

	private void easeTowards(float goal) {
		current += (goal - current) * EASING;

		if (Math.abs(goal - current) < 0.005F) {
			current = goal;
		}
	}
}
