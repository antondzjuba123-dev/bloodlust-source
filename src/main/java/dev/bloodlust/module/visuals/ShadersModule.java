package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.ModeSetting;
import java.util.Optional;
import net.minecraft.resources.Identifier;

/** Changes the colours of the whole picture. These are filters, not shader packs with shadows and water. */
public final class ShadersModule extends Module {
	public final ModeSetting<ScreenLook> look = add(new ModeSetting<>("look", "Look", ScreenLook.VIVID));

	public ShadersModule() {
		super("shaders", "Shaders", "Filters for the picture", Category.VISUALS, Icon.FILM);
	}

	public Optional<Identifier> effect() {
		return isActive() ? Optional.of(look.get().effect) : Optional.empty();
	}
}
