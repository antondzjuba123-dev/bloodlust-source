package dev.bloodlust.lan;

import dev.bloodlust.module.ModuleManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;

/**
 * The guest's side of a LAN world: keeps a host who has Bloodlust up to date, so their server accepts what the modules
 * do. Nothing is sent to a world whose host does not listen for it.
 */
public final class LanGuest {
	private final ModuleManager modules;
	/** What the current host last heard. Volatile because the connection events may come from another thread. */
	private volatile @Nullable PlayerRules lastSent;

	public LanGuest(ModuleManager modules) {
		this.modules = modules;
	}

	public void register() {
		ClientPlayConnectionEvents.INIT.register((handler, client) -> lastSent = null);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> lastSent = null);
	}

	/** Runs after the modules, so the host hears about a change in the same tick. */
	public void tick(Minecraft minecraft) {
		if (minecraft.player == null || minecraft.hasSingleplayerServer()
				|| !ClientPlayNetworking.canSend(PlayerRules.TYPE)) {
			return;
		}

		PlayerRules rules = modules.rulesOf(minecraft.player);

		if (!rules.equals(lastSent)) {
			ClientPlayNetworking.send(rules);
			lastSent = rules;
		}
	}
}
