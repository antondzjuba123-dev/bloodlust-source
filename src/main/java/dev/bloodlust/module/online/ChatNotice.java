package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** A line in your chat window that only you can see, signed the way the Bloodlust commands are. */
public final class ChatNotice {
	private ChatNotice() {
	}

	public static void say(String text, int color) {
		Minecraft.getInstance().gui.getChat().addMessage(Component.literal("Bloodlust ").withColor(Theme.primary() & 0xFFFFFF)
				.append(Component.literal(text).withColor(color & 0xFFFFFF)));
	}
}
