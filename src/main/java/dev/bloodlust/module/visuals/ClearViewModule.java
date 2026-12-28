package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.MultiSetting;
import java.util.EnumSet;

/** Leaves out effects that cover the screen. They still happen: fire burns and rain falls, you just see past it. */
public final class ClearViewModule extends Module {
	public final MultiSetting<Clutter> hidden =
			add(new MultiSetting<>("hidden", "Hide", Clutter.class, EnumSet.range(Clutter.RAIN, Clutter.NAUSEA)));

	public ClearViewModule() {
		super("clear_view", "Clear View", "Hides fog, rain and fire", Category.VISUALS, Icon.CLOUD_OFF);
		alsoKnownAs("NoRender", "AntiBlind");
	}

	public boolean hides(Clutter clutter) {
		return isActive() && hidden.isSelected(clutter);
	}
}
