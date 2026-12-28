package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.setting.TextSetting;

/** Sends the command for the next round when one ends. Which command that is depends on the server. */
public final class AutoQueueModule extends RoundEndModule {
	public AutoQueueModule() {
		super("auto_queue", "Auto Queue", "Joins the next round", Icon.QUEUE, new TextSetting("command",
				"Command for the next round", "", "For example: /play solo", ChatLine.MAX_LENGTH), 3);
	}
}
