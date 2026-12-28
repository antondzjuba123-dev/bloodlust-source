package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;

/** A panel with facts about the server you are on. */
public final class ServerInfoModule extends Module implements FactSource {
	private static final int MAX_LENGTH = 28;

	// Off at first, because it would give away the server in every screenshot.
	public final BooleanSetting address = add(new BooleanSetting("address", "Address", false));
	public final BooleanSetting software = add(new BooleanSetting("software", "Server software", true));
	public final BooleanSetting players = add(new BooleanSetting("players", "Players online", true));
	public final BooleanSetting speed = add(new BooleanSetting("speed", "Speed in TPS", true));
	public final BooleanSetting ping = add(new BooleanSetting("ping", "Ping", true));

	private final ServerClock clock;

	public ServerInfoModule(ServerClock clock) {
		super("server_info", "Server Info", "Software, players and TPS", Category.ONLINE, Icon.TERMINAL);
		alsoKnownAs("ServerBrand", "TPS");
		this.clock = clock;
	}

	@Override
	public List<Fact> facts() {
		Minecraft minecraft = Minecraft.getInstance();
		ClientPacketListener connection = minecraft.getConnection();
		List<Fact> facts = new ArrayList<>();

		if (connection == null || minecraft.player == null) {
			return facts;
		}

		ServerData server = connection.getServerData();

		if (address.get()) {
			facts.add(new Fact("Address", server == null ? "Your own world" : shorten(server.ip)));
		}

		if (software.get() && connection.serverBrand() != null) {
			facts.add(new Fact("Software", shorten(ChatFormatting.stripFormatting(connection.serverBrand()))));
		}

		if (players.get()) {
			facts.add(new Fact("Players", Integer.toString(connection.getOnlinePlayers().size())));
		}

		if (speed.get()) {
			facts.add(new Fact("TPS", String.format(Locale.ROOT, "%.1f", clock.ticksPerSecond())));
		}

		PlayerInfo self = connection.getPlayerInfo(minecraft.player.getUUID());

		if (ping.get() && self != null && !minecraft.hasSingleplayerServer()) {
			facts.add(new Fact("Ping", self.getLatency() + " ms"));
		}

		return facts;
	}

	private static String shorten(String text) {
		return text.length() <= MAX_LENGTH ? text : text.substring(0, MAX_LENGTH) + "...";
	}
}
