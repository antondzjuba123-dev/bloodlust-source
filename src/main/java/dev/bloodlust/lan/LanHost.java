package dev.bloodlust.lan;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/**
 * The host's side of a LAN world: remembers what the server has to know about guests who have Bloodlust too, so it
 * accepts their reach, mining speed and landings. Guests without Bloodlust notice nothing.
 */
public final class LanHost {
	private final Map<UUID, PlayerRules> guests = new ConcurrentHashMap<>();

	public void register() {
		ServerPlayNetworking.registerGlobalReceiver(PlayerRules.TYPE, (rules, context) -> {
			if (isGuest(context.player())) {
				guests.put(context.player().getUUID(), rules.limited());
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> guests.remove(handler.player.getUUID()));
	}

	/** Whether this is the server's copy of a player who is not hosting the world. */
	public static boolean isGuest(ServerPlayer player) {
		return !player.level().getServer().isSingleplayerOwner(player.nameAndId());
	}

	/** Safe to call from any thread. */
	public PlayerRules rulesOf(ServerPlayer guest) {
		return guests.getOrDefault(guest.getUUID(), PlayerRules.NORMAL);
	}
}
