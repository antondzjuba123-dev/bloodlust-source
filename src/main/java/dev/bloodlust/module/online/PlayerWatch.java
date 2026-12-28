package dev.bloodlust.module.online;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

/** Notices who comes and goes by comparing the tab list from one tick to the next. */
final class PlayerWatch {
	/** The tab list fills up right after joining. Everyone who is there by then was there before you. */
	private static final int SETTLE_TICKS = 3 * DelayedLine.TICKS_PER_SECOND;

	/** Names of the players who are new, and of those who are gone. */
	record Change(List<String> joined, List<String> left) {
		boolean isEmpty() {
			return joined.isEmpty() && left.isEmpty();
		}
	}

	private static final Change NOTHING = new Change(List.of(), List.of());

	private final Map<UUID, String> known = new HashMap<>();
	private int ticks;

	Change poll() {
		Minecraft minecraft = Minecraft.getInstance();
		ClientPacketListener connection = minecraft.getConnection();

		if (connection == null || minecraft.player == null) {
			reset();
			return NOTHING;
		}

		Map<UUID, String> now = new HashMap<>();

		for (PlayerInfo info : connection.getOnlinePlayers()) {
			if (!info.getProfile().id().equals(minecraft.player.getUUID())) {
				now.put(info.getProfile().id(), info.getProfile().name());
			}
		}

		List<String> joined = new ArrayList<>();
		List<String> left = new ArrayList<>();
		now.forEach((id, name) -> {
			if (!known.containsKey(id)) {
				joined.add(name);
			}
		});
		known.forEach((id, name) -> {
			if (!now.containsKey(id)) {
				left.add(name);
			}
		});
		known.clear();
		known.putAll(now);

		return ticks++ < SETTLE_TICKS ? NOTHING : new Change(joined, left);
	}

	void reset() {
		known.clear();
		ticks = 0;
	}
}
