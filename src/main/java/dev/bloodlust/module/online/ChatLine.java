package dev.bloodlust.module.online;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.StringUtil;

/** Sends one line the way the chat window does: as a command if it starts with a slash, otherwise as a message. */
public final class ChatLine {
	public static final int MAX_LENGTH = 256;

	private ChatLine() {
	}

	public static void send(LocalPlayer player, String text) {
		String line = StringUtil.trimChatMessage(StringUtil.filterText(text).strip());

		if (line.startsWith("/")) {
			player.connection.sendCommand(line.substring(1));
		} else if (!line.isEmpty()) {
			player.connection.sendChat(line);
		}
	}
}
