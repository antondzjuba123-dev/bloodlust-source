package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;

/** Lights up dark places by raising the brightness far past the limit in the video settings. */
public final class FullbrightModule extends Module {
	private static final float MAX_EXTRA = 16;
	/** Share of the remaining difference to close every tick, so the light fades in and out. */
	private static final float EASING = 0.3F;

	public final NumberSetting strength = add(new NumberSetting("strength", "Brightness", 100, 10, 100, 5, "%"));

	private float extra;

	public FullbrightModule() {
		super("fullbright", "Fullbright", "See in the dark", Category.VISUALS, Icon.SUN);
	}

	public float apply(float brightness) {
		return brightness + extra;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		easeTowards(strength.get().floatValue() / 100 * MAX_EXTRA);
	}

	@Override
	protected void onIdleTick(LocalPlayer player) {
		easeTowards(0);
	}

	@Override
	protected void onWorldLeft() {
		extra = 0;
	}

	private void easeTowards(float goal) {
		extra += (goal - extra) * EASING;

		if (Math.abs(goal - extra) < 0.01F) {
			extra = goal;
		}
	}
}
