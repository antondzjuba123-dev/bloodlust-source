package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;

/** Chooses what the info panel and the module list show. The classes in {@link dev.bloodlust.hud} draw them. */
public final class InfoHudModule extends Module {
	public final BooleanSetting position = add(new BooleanSetting("position", "Position", true));
	public final BooleanSetting otherDimension = add(new BooleanSetting("other_dimension", "Nether position", false));
	public final BooleanSetting direction = add(new BooleanSetting("direction", "Direction", true));
	public final BooleanSetting biome = add(new BooleanSetting("biome", "Biome", false));
	public final BooleanSetting speed = add(new BooleanSetting("speed", "Speed", true));
	public final BooleanSetting time = add(new BooleanSetting("time", "Day and time", true));
	public final BooleanSetting fps = add(new BooleanSetting("fps", "FPS", true));
	public final BooleanSetting ping = add(new BooleanSetting("ping", "Ping on servers", true));
	public final BooleanSetting moduleList = add(new BooleanSetting("module_list", "Active modules", true));

	public InfoHudModule() {
		super("info_hud", "Info HUD", "Position, time and FPS", Category.VISUALS, Icon.INFO);
		alsoKnownAs("CustomHUD", "FPSCounter", "PingDisplay", "LatencyDisplay", "Coordinates", "DirectionHUD", "ArrayList");
	}
}
