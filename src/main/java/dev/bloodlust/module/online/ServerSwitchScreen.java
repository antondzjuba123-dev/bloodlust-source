package dev.bloodlust.module.online;

import dev.bloodlust.Bloodlust;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** One button for each server on your list. */
final class ServerSwitchScreen extends Screen {
	private static final int BUTTON_WIDTH = 150;
	private static final int ROW = 24;
	private static final int GAP = 4;
	private static final int TOP = 40;
	private static final int BOTTOM = 40;

	ServerSwitchScreen() {
		super(Component.literal("Switch server"));
	}

	@Override
	protected void init() {
		ServerList servers = new ServerList(minecraft);
		servers.load();
		StringWidget title = new StringWidget(servers.size() == 0 ? Component.literal("Your server list is empty") : getTitle(),
				font);
		title.setPosition((width - title.getWidth()) / 2, TOP / 2);
		addRenderableWidget(title);

		int columns = Math.max(1, (width - 2 * GAP) / (BUTTON_WIDTH + GAP));
		int rows = Math.max(1, (height - TOP - BOTTOM) / ROW);
		int count = Math.min(servers.size(), columns * rows);
		int used = Math.clamp(Math.ceilDiv(count, rows), 1, columns);
		int left = (width - used * (BUTTON_WIDTH + GAP) + GAP) / 2;

		for (int i = 0; i < count; i++) {
			ServerData server = servers.get(i);
			addRenderableWidget(Button.builder(Component.literal(server.name), button -> switchTo(server))
					.bounds(left + i / rows * (BUTTON_WIDTH + GAP), TOP + i % rows * ROW, BUTTON_WIDTH, ROW - GAP).build());
		}

		addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
				.bounds((width - BUTTON_WIDTH) / 2, height - BOTTOM + GAP * 2, BUTTON_WIDTH, ROW - GAP).build());
	}

	@Override
	protected void repositionElements() {
		rebuildWidgets();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private void switchTo(ServerData server) {
		Bloodlust.modules().autoReconnect.forget();
		minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
		AutoReconnectModule.connect(server);
	}
}
