package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/**
 * Takes a tool out of your hand before it breaks, and holds the next best one from your hotbar instead. It only acts
 * while you use the tool, so you can still pick a worn one on purpose.
 */
public final class DurabilitySaverModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final double SAME_ITEM_BONUS = 10_000;

	public final NumberSetting uses = add(new NumberSetting("uses", "Swap when down to", 5, 1, 50, 1, " uses"));
	public final BooleanSetting putAway = add(new BooleanSetting("put_away", "Put it away if there is no spare", true));

	public DurabilitySaverModule() {
		super("durability_saver", "Durability Saver", "Swaps tools out before they break", Category.PLAYER, Icon.ANVIL);
		alsoKnownAs("SaveTool", "AntiBreak");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		Inventory inventory = player.getInventory();
		ItemStack held = player.getMainHandItem();

		if (minecraft.screen != null || player.hasInfiniteMaterials() || !isWearingOut(held) || !isUsing(minecraft, player)) {
			return;
		}

		int slot = findSpare(inventory, held);

		if (slot == NOT_FOUND && putAway.get()) {
			slot = findEmptyHanded(inventory);
		}

		if (slot != NOT_FOUND) {
			inventory.setSelectedSlot(slot);
		}
	}

	private boolean isWearingOut(ItemStack stack) {
		return stack.isDamageableItem() && ItemStats.usesLeft(stack) <= uses.get();
	}

	private static boolean isUsing(Minecraft minecraft, LocalPlayer player) {
		return minecraft.options.keyAttack.isDown() || minecraft.options.keyUse.isDown() || player.isUsingItem()
				|| minecraft.gameMode != null && minecraft.gameMode.isDestroying();
	}

	/** The hotbar tool that does the same job and has the most left. The same item is preferred over a similar one. */
	private int findSpare(Inventory inventory, ItemStack held) {
		int best = NOT_FOUND;
		double bestScore = 0;

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (slot == inventory.getSelectedSlot() || !stack.isDamageableItem() || isWearingOut(stack)
					|| !ToolKind.same(stack, held)) {
				continue;
			}

			double score = ItemStats.usesLeft(stack) + (stack.is(held.getItem()) ? SAME_ITEM_BONUS : 0);

			if (score > bestScore) {
				best = slot;
				bestScore = score;
			}
		}

		return best;
	}

	/** An empty slot, or failing that, something that does not wear out and does not place anything. */
	private static int findEmptyHanded(Inventory inventory) {
		int fallback = NOT_FOUND;

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (stack.isEmpty()) {
				return slot;
			}

			if (fallback == NOT_FOUND && !stack.isDamageableItem() && !(stack.getItem() instanceof BlockItem)) {
				fallback = slot;
			}
		}

		return fallback;
	}
}
