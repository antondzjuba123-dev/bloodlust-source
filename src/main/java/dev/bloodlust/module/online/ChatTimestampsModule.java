package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;

/** Writes the time in front of every line in the chat window. Only you see it, nothing is sent. */
public final class ChatTimestampsModule extends Module {
	public final BooleanSetting hours24 = add(new BooleanSetting("hours_24", "24-hour clock", true));
	public final BooleanSetting seconds = add(new BooleanSetting("seconds", "Show seconds", false));

	public ChatTimestampsModule() {
		super("chat_timestamps", "Chat Timestamps", "Shows the time of every message", Category.ONLINE, Icon.CLOCK);
		ChatPipeline.add(ChatPipeline.STAMP, this::stamp);
	}

	private Component stamp(Component line, ChatComponent chat, boolean system) {
		if (!isActive()) {
			return line;
		}

		String pattern = (hours24.get() ? "HH:mm" : "h:mm") + (seconds.get() ? ":ss" : "") + (hours24.get() ? "" : " a");
		String time = LocalTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH));
		return Component.empty().append(Component.literal("[" + time + "] ").withStyle(ChatFormatting.GRAY)).append(line);
	}
}
