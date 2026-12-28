package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;

/** Jumps to a height you choose. Sneaking keeps the normal jump. */
public final class HighJumpModule extends Module {
	private static final double GRAVITY = 0.08;
	private static final double DRAG = 0.98;
	private static final double MAX_VELOCITY = 4;

	public final NumberSetting height = add(new NumberSetting("height", "Height", 3, 1.5, 10, 0.5, " blocks"));

	public HighJumpModule() {
		super("high_jump", "High Jump", "Jump several blocks high", Category.MOVEMENT, Icon.ARROW_UP);
	}

	public float apply(LocalPlayer player, float normal) {
		return isActive() && !player.isShiftKeyDown() ? Math.max(normal, (float) velocityFor(height.get())) : normal;
	}

	/** Gravity and drag act once per tick, so there is no neat formula. Narrowing it down is quick enough. */
	private static double velocityFor(double height) {
		double low = 0;
		double high = MAX_VELOCITY;

		for (int i = 0; i < 24; i++) {
			double middle = (low + high) / 2;

			if (heightOf(middle) < height) {
				low = middle;
			} else {
				high = middle;
			}
		}

		return high;
	}

	private static double heightOf(double velocity) {
		double height = 0;

		for (double speed = velocity; speed > 0; speed = (speed - GRAVITY) * DRAG) {
			height += speed;
		}

		return height;
	}
}
