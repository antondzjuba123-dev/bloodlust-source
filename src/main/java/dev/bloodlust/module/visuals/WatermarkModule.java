package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.TextSetting;

/** A small sign in the top left corner. {@link dev.bloodlust.hud.WatermarkHud} draws it. */
public final class WatermarkModule extends Module {
	private static final int MAX_LENGTH = 24;

	public final TextSetting text = add(new TextSetting("text", "Text", "", "Bloodlust Client", MAX_LENGTH));
	public final BooleanSetting version = add(new BooleanSetting("version", "Version", true));
	public final BooleanSetting fps = add(new BooleanSetting("fps", "FPS", true));
	public final BooleanSetting clock = add(new BooleanSetting("clock", "Time of day", true));

	public WatermarkModule() {
		super("watermark", "Watermark", "The name in the corner", Category.VISUALS, Icon.FLAG);
		setEnabled(true);
	}
}
