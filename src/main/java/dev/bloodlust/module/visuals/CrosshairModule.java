package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;

/** Replaces the game's crosshair with your own. {@link dev.bloodlust.hud.CrosshairHud} draws it. */
public final class CrosshairModule extends Module {
	public final NumberSetting length = add(new NumberSetting("length", "Length", 4, 0, 15, 0.5, ""));
	public final NumberSetting gap = add(new NumberSetting("gap", "Gap", 2, 0, 10, 0.5, ""));
	public final NumberSetting width = add(new NumberSetting("width", "Width", 1, 0.5, 4, 0.5, ""));
	public final BooleanSetting dot = add(new BooleanSetting("dot", "Dot in the middle", false));
	public final BooleanSetting outline = add(new BooleanSetting("outline", "Dark outline", true));
	public final BooleanSetting accent = add(new BooleanSetting("accent", "Accent colour", true));
	public final BooleanSetting react = add(new BooleanSetting("react", "Red on somebody in reach", true));
	public final BooleanSetting charge = add(new BooleanSetting("charge", "Attack charge below it", true));

	public CrosshairModule() {
		super("crosshair", "Crosshair", "Design your own crosshair", Category.VISUALS, Icon.CROSSHAIR);
	}

	/** In third person the game shows no crosshair at all, and neither does this. */
	public boolean replacesCrosshair() {
		return isActive() && Minecraft.getInstance().options.getCameraType().isFirstPerson();
	}
}
