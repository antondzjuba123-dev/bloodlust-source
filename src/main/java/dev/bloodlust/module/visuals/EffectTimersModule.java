package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;

/** Adds numbers to the game's effect icons. {@link dev.bloodlust.hud.EffectTimerHud} draws them. */
public final class EffectTimersModule extends Module {
	public final BooleanSetting level = add(new BooleanSetting("level", "Show the level", true));

	public EffectTimersModule() {
		super("effect_timers", "Effect Timers", "How long effects last", Category.VISUALS, Icon.POTION);
		alsoKnownAs("PotionHUD");
	}
}
