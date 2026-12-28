package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.TextSetting;
import java.util.Locale;
import net.minecraft.client.player.LocalPlayer;

/**
 * Sends a line when a round ends, which it recognises by what the server writes in the chat or across the screen. Most
 * players are dead or watching at that moment, so this works while the module is not active too.
 */
abstract class RoundEndModule extends Module {
	private static final int BREAK_SECONDS = 15;
	private static final int MAX_SIGNS_LENGTH = 160;
	private static final String AFTER_NAME = ": ";

	private final TextSetting text;
	private final NumberSetting delay;
	private final TextSetting signs;
	private final DelayedLine line = new DelayedLine(BREAK_SECONDS);

	RoundEndModule(String id, String name, String description, Icon icon, TextSetting text, double delay) {
		super(id, name, description, Category.ONLINE, icon);
		this.text = add(text);
		this.delay = add(new NumberSetting("delay", "Wait", delay, 0, 20, 0.5, " seconds"));
		this.signs = add(new TextSetting("signs", "When the game says", "winner, victory, game over, won the game",
				"Words, with commas between them", MAX_SIGNS_LENGTH));
	}

	public final void onGameText(String message) {
		if (isEnabled() && isEnd(message)) {
			line.send(text.get(), delay.get());
		}
	}

	/** Somebody who only writes one of the words in the chat does not end the round. */
	private boolean isEnd(String message) {
		String lower = message.toLowerCase(Locale.ROOT);
		int afterName = lower.indexOf(AFTER_NAME);
		return signs.parts().stream().mapToInt(sign -> lower.indexOf(sign.toLowerCase(Locale.ROOT)))
				.anyMatch(at -> at >= 0 && (afterName < 0 || at < afterName));
	}

	@Override
	protected final void onTick(LocalPlayer player) {
		line.tick(player);
	}

	@Override
	protected final void onIdleTick(LocalPlayer player) {
		if (isEnabled()) {
			line.tick(player);
		} else {
			line.cancel();
		}
	}

	@Override
	protected final void onWorldLeft() {
		line.cancel();
	}
}
