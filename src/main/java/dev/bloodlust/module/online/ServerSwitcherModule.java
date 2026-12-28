package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;

/** Opens your server list while you play, to go straight to another one. Switches itself off right after. */
public final class ServerSwitcherModule extends Module {
	/** The module may have been left on when the game was closed. */
	private static final int TICKS_AFTER_JOINING = 20;

	public ServerSwitcherModule() {
		super("server_switcher", "Server Switcher", "Changes servers in one click", Category.ONLINE, Icon.GAMEPAD);
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		setEnabled(false);

		if (player.tickCount >= TICKS_AFTER_JOINING) {
			Minecraft.getInstance().setScreen(createScreen());
		}
	}

	public Screen createScreen() {
		return new ServerSwitchScreen();
	}
}
