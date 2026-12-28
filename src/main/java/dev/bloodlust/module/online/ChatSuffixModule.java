package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.TextSetting;

/** Adds something before and after every chat message. Commands stay as they are. */
public final class ChatSuffixModule extends Module {
	private static final int MAX_PART = 40;

	public final TextSetting before = add(new TextSetting("before", "Before the message", "", "Nothing", MAX_PART));
	public final TextSetting after = add(new TextSetting("after", "After the message", "| Bloodlust", "Nothing", MAX_PART));

	public ChatSuffixModule() {
		super("chat_suffix", "Chat Suffix", "Signs your chat messages", Category.ONLINE, Icon.TYPE);
	}

	/** A message that would get too long goes out without the additions. */
	public String apply(String message) {
		String signed = (before.get().strip() + " " + message + " " + after.get().strip()).strip();
		return isActive() && signed.length() <= ChatLine.MAX_LENGTH ? signed : message;
	}
}
