package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.setting.TextSetting;

/** Says good game when a round ends. */
public final class AutoGgModule extends RoundEndModule {
	public AutoGgModule() {
		super("auto_gg", "Auto GG", "Says GG after a round", Icon.TROPHY,
				new TextSetting("message", "Message", "GG", "Nothing", ChatLine.MAX_LENGTH), 1);
	}
}
