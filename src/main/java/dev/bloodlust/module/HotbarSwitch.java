package dev.bloodlust.module;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;

/** Changes the selected hotbar slot and remembers where to go back to. */
public final class HotbarSwitch {
	private static final int NONE = -1;

	private int before = NONE;
	private int chosen = NONE;

	public void to(LocalPlayer player, int slot) {
		Inventory inventory = player.getInventory();

		if (before == NONE || inventory.getSelectedSlot() != chosen) {
			before = inventory.getSelectedSlot();
		}

		chosen = slot;
		inventory.setSelectedSlot(slot);
	}

	/** Returns to the earlier slot, unless the player has picked another one in the meantime. */
	public void back(LocalPlayer player) {
		if (before != NONE && player.getInventory().getSelectedSlot() == chosen) {
			player.getInventory().setSelectedSlot(before);
		}

		forget();
	}

	public void forget() {
		before = NONE;
		chosen = NONE;
	}
}
