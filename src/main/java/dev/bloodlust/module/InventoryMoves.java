package dev.bloodlust.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;

/** Moves items the same way clicking in the inventory screen does, so the server always agrees with the result. */
public final class InventoryMoves {
	private static final int LEFT_BUTTON = 0;
	/** What the game sends when Ctrl is held together with the drop key. */
	private static final int WHOLE_STACK = 1;

	private InventoryMoves() {
	}

	/** Whether clicks reach the player's own inventory: no chest is open, and nothing is on the cursor. */
	public static boolean isReady(LocalPlayer player) {
		return Minecraft.getInstance().gameMode != null && player.containerMenu == player.inventoryMenu
				&& player.inventoryMenu.getCarried().isEmpty();
	}

	/** Swaps a main inventory or hotbar slot with a hotbar slot, or with {@link Inventory#SLOT_OFFHAND}. */
	public static void swap(LocalPlayer player, int slot, int hotbarSlot) {
		click(player, player.inventoryMenu, menuSlot(slot), hotbarSlot, ClickType.SWAP);
	}

	/** Throws the whole stack in this slot out of the inventory. */
	public static void throwAway(LocalPlayer player, int slot) {
		click(player, player.inventoryMenu, menuSlot(slot), WHOLE_STACK, ClickType.THROW);
	}

	/**
	 * Picks up a stack and puts it down somewhere else. Equal items are merged, different ones change places. Whatever
	 * is left over goes back to where the stack came from.
	 */
	public static void carry(LocalPlayer player, int fromMenuSlot, int toMenuSlot) {
		carry(player, player.inventoryMenu, fromMenuSlot, toMenuSlot);
	}

	/** The same in any window that is open, such as a chest. */
	public static void carry(LocalPlayer player, AbstractContainerMenu menu, int fromMenuSlot, int toMenuSlot) {
		click(player, menu, fromMenuSlot, LEFT_BUTTON, ClickType.PICKUP);
		click(player, menu, toMenuSlot, LEFT_BUTTON, ClickType.PICKUP);

		if (!menu.getCarried().isEmpty()) {
			click(player, menu, fromMenuSlot, LEFT_BUTTON, ClickType.PICKUP);
		}
	}

	/** The inventory screen numbers the hotbar after the main inventory. */
	public static int menuSlot(int slot) {
		return Inventory.isHotbarSlot(slot) ? InventoryMenu.USE_ROW_SLOT_START + slot : slot;
	}

	private static void click(LocalPlayer player, AbstractContainerMenu menu, int menuSlot, int button, ClickType type) {
		Minecraft.getInstance().gameMode.handleInventoryMouseClick(menu.containerId, menuSlot, button, type, player);
	}
}
