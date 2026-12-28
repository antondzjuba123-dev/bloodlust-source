package dev.bloodlust.module;

import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/**
 * A number the integrated server may read from its own thread. The server checks things like mining speed and reach
 * for itself, so both sides have to agree on them. The number only counts for your own player: guests in your LAN
 * world send their own numbers, see {@link dev.bloodlust.lan.LanHost}.
 */
public final class SharedValue {
	private volatile @Nullable Entry entry;

	public void set(Player player, double value) {
		entry = new Entry(player.getUUID(), value);
	}

	public void clear() {
		entry = null;
	}

	public double get(Player player, double fallback) {
		Entry current = entry;
		return current != null && current.player.equals(player.getUUID()) ? current.value : fallback;
	}

	private record Entry(UUID player, double value) {
	}
}
