package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.ModeSetting;
import java.util.Optional;
import net.minecraft.resources.Identifier;

/** Mixes a part of the last picture into the next one. Panels and menus stay sharp. */
public final class MotionBlurModule extends Module {
	public final ModeSetting<BlurStrength> strength = add(new ModeSetting<>("strength", "Strength", BlurStrength.LIGHT));

	public MotionBlurModule() {
		super("motion_blur", "Motion Blur", "Smears fast movement", Category.VISUALS, Icon.WAVES);
	}

	public Optional<Identifier> effect() {
		return isActive() ? Optional.of(strength.get().effect) : Optional.empty();
	}
}
