package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.InventoryMoves;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Puts a new stack in your hand the moment the one you were using runs out, or the tool you were using breaks. */
public final class AutoReplaceModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final int NO_SLOT = -1;
	/** A tool that disappears with this many uses left has broken. With more, the player threw it away. */
	private static final int BREAKING_USES = 2;
	private static final double SAME_ITEM_BONUS = 1000;

	public final BooleanSetting blocks = add(new BooleanSetting("blocks", "Replace used-up stacks", true));
	public final BooleanSetting tools = add(new BooleanSetting("tools", "Replace broken tools", true));

	/** What was in the selected slot a tick ago. */
	private ItemStack before = ItemStack.EMPTY;
	private int beforeSlot = NO_SLOT;

	public AutoReplaceModule() {
		super("auto_replace", "Auto Replace", "Takes a new stack when yours runs out", Category.PLAYER, Icon.HAND);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Inventory inventory = player.getInventory();
		int selected = inventory.getSelectedSlot();
		ItemStack now = inventory.getItem(selected);

		if (Minecraft.getInstance().screen != null || player.hasInfiniteMaterials()) {
			forget(); // Whatever disappears now was moved on purpose.
			return;
		}

		if (selected != beforeSlot) {
			forget();
		}

		if (now.isEmpty() && !before.isEmpty() && InventoryMoves.isReady(player)) {
			int source = find(inventory, before);
			before = ItemStack.EMPTY;

			if (source != NOT_FOUND) {
				InventoryMoves.swap(player, source, selected);
			}
		}

		if (!now.isEmpty()) {
			before = now.copy();
			beforeSlot = selected;
		} else if (before.isEmpty()) {
			beforeSlot = NO_SLOT;
		}
	}

	/** The best matching stack in the main inventory, or {@link #NOT_FOUND} if what ran out should not be replaced. */
	private int find(Inventory inventory, ItemStack gone) {
		boolean tool = gone.isDamageableItem();

		if (tool ? !tools.get() || ItemStats.usesLeft(gone) > BREAKING_USES : !blocks.get() || gone.getCount() > 1) {
			return NOT_FOUND;
		}

		int best = NOT_FOUND;
		double bestScore = 0;

		for (int slot = Inventory.getSelectionSize(); slot < inventory.getNonEquipmentItems().size(); slot++) {
			double score = score(inventory.getItem(slot), gone, tool);

			if (score > bestScore) {
				best = slot;
				bestScore = score;
			}
		}

		return best;
	}

	private static double score(ItemStack candidate, ItemStack gone, boolean tool) {
		if (candidate.isEmpty()) {
			return 0;
		}

		if (!tool) {
			return ItemStack.isSameItemSameComponents(candidate, gone) ? candidate.getCount() : 0;
		}

		if (!candidate.isDamageableItem() || ItemStats.isWornOut(candidate) || !ToolKind.same(candidate, gone)) {
			return 0;
		}

		return ItemStats.usesLeft(candidate) + (candidate.is(gone.getItem()) ? SAME_ITEM_BONUS : 0);
	}

	private void forget() {
		before = ItemStack.EMPTY;
		beforeSlot = NO_SLOT;
	}

	@Override
	protected void onDeactivate() {
		forget();
	}

	@Override
	protected void onWorldLeft() {
		forget();
	}
}
