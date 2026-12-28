package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.KillTracker;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.TextSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/** Writes a message after you beat another player. */
public final class KillMessageModule extends Module {
	private static final int BREAK_SECONDS = 5;
	private static final double DELAY = 0.5;

	public final TextSetting message = add(new TextSetting("message", "Message", "Good fight, {name}!", "Nothing",
			ChatLine.MAX_LENGTH));

	private final KillTracker kills;
	private final DelayedLine line = new DelayedLine(BREAK_SECONDS);

	public KillMessageModule(KillTracker kills) {
		super("kill_message", "Kill Message", "Writes after a won fight", Category.ONLINE, Icon.SKULL);
		alsoKnownAs("AutoL");
		this.kills = kills;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		kills.justDied().stream().filter(Player.class::isInstance).map(Player.class::cast).findFirst()
				.ifPresent(loser -> line.send(message.get().replace("{name}", loser.getGameProfile().name()), DELAY));
		line.tick(player);
	}

	@Override
	protected void onDeactivate() {
		line.cancel();
	}
}
