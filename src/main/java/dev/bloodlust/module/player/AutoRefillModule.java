package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.InventoryMoves;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Tops up hotbar stacks from the rest of the inventory, and puts in a new tool when one breaks. */
public final class AutoRefillModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final int TICKS_BETWEEN_MOVES = 4;
	/** A tool that disappears with this many uses left has broken. With more, the player threw it away. */
	private static final int BREAKING_USES = 2;

	public final NumberSetting threshold = add(new NumberSetting("threshold", "Refill when down to", 8, 1, 32, 1, " items"));
	public final BooleanSetting tools = add(new BooleanSetting("tools", "Replace broken tools", true));

	/** The last item seen in each hotbar slot. */
	private final ItemStack[] before = new ItemStack[Inventory.getSelectionSize()];
	private int pause;

	public AutoRefillModule() {
		super("auto_refill", "Auto Refill", "Keeps your hotbar stocked", Category.PLAYER, Icon.REFILL);
		forget();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (Minecraft.getInstance().screen != null || player.hasInfiniteMaterials()) {
			forget(); // Whatever disappears now was moved on purpose.
			return;
		}

		if (pause > 0) {
			pause--;
		} else if (InventoryMoves.isReady(player)) {
			refillOne(player);
		}

		for (int slot = 0; slot < before.length; slot++) {
			ItemStack now = player.getInventory().getItem(slot);

			if (!now.isEmpty()) {
				before[slot] = now.copy();
			}
		}
	}

	private void refillOne(LocalPlayer player) {
		Inventory inventory = player.getInventory();

		for (int slot = 0; slot < before.length; slot++) {
			if (player.isUsingItem() && slot == inventory.getSelectedSlot()) {
				continue;
			}

			ItemStack stack = inventory.getItem(slot);
			int source = stack.isEmpty() ? findTool(inventory, slot) : findMore(inventory, stack);

			if (source != NOT_FOUND) {
				InventoryMoves.carry(player, InventoryMoves.menuSlot(source), InventoryMoves.menuSlot(slot));
				pause = TICKS_BETWEEN_MOVES;
				return;
			}
		}
	}

	/** The smallest matching stack outside the hotbar, so that leftovers are used up first. */
	private int findMore(Inventory inventory, ItemStack stack) {
		if (stack.getCount() > threshold.get() || stack.getCount() >= stack.getMaxStackSize()) {
			return NOT_FOUND;
		}

		int best = NOT_FOUND;
		int bestCount = Integer.MAX_VALUE;

		for (int i = before.length; i < inventory.getNonEquipmentItems().size(); i++) {
			ItemStack candidate = inventory.getItem(i);

			if (ItemStack.isSameItemSameComponents(candidate, stack) && candidate.getCount() < bestCount) {
				best = i;
				bestCount = candidate.getCount();
			}
		}

		return best;
	}

	/** The least worn tool of the kind that just broke in this slot. */
	private int findTool(Inventory inventory, int slot) {
		ItemStack broken = before[slot];
		before[slot] = ItemStack.EMPTY;

		if (!tools.get() || !broken.isDamageableItem() || ItemStats.usesLeft(broken) > BREAKING_USES) {
			return NOT_FOUND;
		}

		int best = NOT_FOUND;

		for (int i = before.length; i < inventory.getNonEquipmentItems().size(); i++) {
			if (inventory.getItem(i).is(broken.getItem()) && (best == NOT_FOUND
					|| ItemStats.usesLeft(inventory.getItem(i)) > ItemStats.usesLeft(inventory.getItem(best)))) {
				best = i;
			}
		}

		return best;
	}

	private void forget() {
		Arrays.fill(before, ItemStack.EMPTY);
	}

	@Override
	protected void onDeactivate() {
		forget();
		pause = 0;
	}
}
