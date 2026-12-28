package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Joins the server again after the connection was lost. Leaving on your own, or through Auto Leave, does not count. */
public final class AutoReconnectModule extends Module {
	private static final int TICKS_PER_SECOND = 20;
	private static final int BUTTON_WIDTH = 200;
	/** After this long on the server, the connection works again and the tries start over. */
	private static final int SETTLED_TICKS = 600;

	public final NumberSetting delay = add(new NumberSetting("delay", "Wait", 5, 1, 60, 1, " seconds"));
	public final NumberSetting tries = add(new NumberSetting("tries", "Give up after", 5, 1, 20, 1, " tries"));

	private @Nullable ServerData server;
	private @Nullable Screen waitingOn;
	private @Nullable Button button;
	private int ticksLeft;
	private int tried;

	public AutoReconnectModule() {
		super("auto_reconnect", "Auto Reconnect", "Joins again after a kick", Category.ONLINE, Icon.RECONNECT);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		server = Minecraft.getInstance().getCurrentServer();

		if (player.tickCount >= SETTLED_TICKS) {
			tried = 0;
		}
	}

	@Override
	protected void onWorldLeft() {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.screen instanceof TitleScreen || minecraft.screen instanceof JoinMultiplayerScreen) {
			forget();
		}

		if (!isEnabled() || server == null || !(minecraft.screen instanceof DisconnectedScreen)) {
			return;
		}

		if (minecraft.screen != waitingOn) {
			waitingOn = minecraft.screen;
			ticksLeft = delay.get().intValue() * TICKS_PER_SECOND;
		}

		if (button != null) {
			button.setMessage(label());
		}

		if (tried < tries.get() && ticksLeft-- <= 0) {
			tried++;
			reconnect();
		}
	}

	/** You meant to leave, so stay away. */
	public void forget() {
		server = null;
		waitingOn = null;
		button = null;
		tried = 0;
	}

	/** The button for the screen that says why the connection was lost. Empty if there is no server to go back to. */
	public Optional<Button> createButton() {
		if (!isEnabled() || server == null) {
			return Optional.empty();
		}

		ticksLeft = delay.get().intValue() * TICKS_PER_SECOND;
		button = Button.builder(label(), pressed -> reconnect()).width(BUTTON_WIDTH).build();
		return Optional.of(button);
	}

	private Component label() {
		return Component.literal(tried < tries.get()
				? "Reconnect (" + Math.ceilDiv(Math.max(0, ticksLeft), TICKS_PER_SECOND) + ")"
				: "Reconnect");
	}

	private void reconnect() {
		if (server != null) {
			button = null;
			connect(server);
		}
	}

	static void connect(ServerData server) {
		ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), Minecraft.getInstance(),
				ServerAddress.parseString(server.ip), server, false, null);
	}
}
