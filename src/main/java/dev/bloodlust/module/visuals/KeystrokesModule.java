package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;

/** Chooses which keys to show. {@link dev.bloodlust.hud.KeystrokesHud} draws them. */
public final class KeystrokesModule extends Module {
	public final BooleanSetting mouse = add(new BooleanSetting("mouse", "Mouse buttons", true));
	public final BooleanSetting clicks = add(new BooleanSetting("clicks", "Clicks per second", true));
	public final BooleanSetting jump = add(new BooleanSetting("jump", "Jump key", true));

	public KeystrokesModule() {
		super("keystrokes", "Keystrokes", "Shows keys you press", Category.VISUALS, Icon.KEYBOARD);
		alsoKnownAs("CPSCounter");
		clicks.showWhen(mouse::get);
	}
}
