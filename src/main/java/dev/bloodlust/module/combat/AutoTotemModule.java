package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.InventoryMoves;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Keeps a totem of undying in the off hand, and puts in the next one after it was used. */
public final class AutoTotemModule extends Module {
	private static final int NOT_FOUND = -1;
	/** The wait after a swap. It doubles for every swap in a row that did not hold. */
	private static final int TICKS_BETWEEN_TRIES = 2;
	private static final int LONGEST_WAIT = 40;
	private static final int MOST_DOUBLINGS = 4;
	/** How long a totem has to stay in the off hand before the swap counts as having worked. */
	private static final int TICKS_TO_SETTLE = 10;

	public final BooleanSetting replace = add(new BooleanSetting("replace", "Replace other items", true));

	private int wait;
	private int settled;
	private int failures;
	private boolean tried;

	public AutoTotemModule() {
		super("auto_totem", "Auto Totem", "Always holds a totem", Category.COMBAT, Icon.HEART);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		ItemStack held = player.getOffhandItem();

		if (wait > 0) {
			wait--;
		}

		if (isTotem(held)) {
			// A server that undoes the swap puts the old item back a few ticks later. Only a totem that stays counts.
			if (++settled >= TICKS_TO_SETTLE) {
				failures = 0;
				tried = false;
			}

			return;
		}

		settled = 0;
		boolean usingOffHand = player.isUsingItem() && player.getUsedItemHand() == InteractionHand.OFF_HAND;

		if (wait > 0 || !held.isEmpty() && !replace.get() || usingOffHand || !InventoryMoves.isReady(player)) {
			return;
		}

		int slot = findTotem(player.getInventory());

		if (slot == NOT_FOUND) {
			return;
		}

		// Still no totem after an earlier swap: the server or the inventory did not take it. Slow down instead of
		// sending a click every tick, which makes the item and the player's movement flicker.
		if (tried) {
			failures = Math.min(failures + 1, MOST_DOUBLINGS);
		}

		InventoryMoves.swap(player, slot, Inventory.SLOT_OFFHAND);
		tried = true;
		wait = Math.min(LONGEST_WAIT, TICKS_BETWEEN_TRIES << failures);
	}

	@Override
	protected void onDeactivate() {
		wait = 0;
		settled = 0;
		failures = 0;
		tried = false;
	}

	/** Looks in the main inventory first and in the hotbar last. */
	private static int findTotem(Inventory inventory) {
		int size = inventory.getNonEquipmentItems().size();

		for (int i = 0; i < size; i++) {
			int slot = (i + Inventory.getSelectionSize()) % size;

			if (isTotem(inventory.getItem(slot))) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	private static boolean isTotem(ItemStack stack) {
		return stack.has(DataComponents.DEATH_PROTECTION);
	}
}
