package dev.bloodlust.module.online;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.TextSetting;
import net.minecraft.client.player.LocalPlayer;

/** Sends a message or command you wrote beforehand, with one key. It can start a script too. Switches itself off again. */
public final class FastChatModule extends Module {
	/** The module may have been left on when the game was closed. */
	private static final int TICKS_AFTER_JOINING = 20;

	public final TextSetting message = add(new TextSetting("message", "Message or command", "", "For example: /home",
			ChatLine.MAX_LENGTH));

	public FastChatModule() {
		super("fast_chat", "Fast Chat", "Sends a line with one key", Category.ONLINE, Icon.QUOTE);
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		setEnabled(false);

		if (message.isBlank()) {
			Bloodlust.toasts().warn("Fast Chat has nothing to send", "Write a message in its settings first");
		} else if (player.tickCount >= TICKS_AFTER_JOINING && !Bloodlust.commands().handle(message.get())) {
			ChatLine.send(player, message.get());
		}
	}
}
