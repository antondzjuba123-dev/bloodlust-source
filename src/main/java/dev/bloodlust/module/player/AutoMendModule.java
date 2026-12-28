package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.InventoryMoves;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

/** Puts damaged gear with Mending into your off hand, one after the other, so that experience repairs all of it. */
public final class AutoMendModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final int TICKS_BETWEEN_CHECKS = 10;

	private int pause;

	public AutoMendModule() {
		super("auto_mend", "Auto Mend", "Repairs gear in your off hand", Category.PLAYER, Icon.MEND);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (pause-- > 0) {
			return;
		}

		pause = TICKS_BETWEEN_CHECKS;
		ItemStack held = player.getOffhandItem();

		// Anything else in the off hand, such as a shield without Mending or a totem, is there for a reason.
		if (Minecraft.getInstance().screen != null || !InventoryMoves.isReady(player) || player.isUsingItem()
				|| !held.isEmpty() && (held.isDamaged() || !hasMending(player, held))) {
			return;
		}

		int slot = findDamaged(player);

		if (slot != NOT_FOUND) {
			InventoryMoves.swap(player, slot, Inventory.SLOT_OFFHAND);
		}
	}

	/** The most worn item that can be repaired. The one in your hand gets its share already. */
	private static int findDamaged(LocalPlayer player) {
		Inventory inventory = player.getInventory();
		int best = NOT_FOUND;
		double mostWorn = 0;

		for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (slot == inventory.getSelectedSlot() || !stack.isDamaged() || !hasMending(player, stack)) {
				continue;
			}

			double worn = (double) stack.getDamageValue() / stack.getMaxDamage();

			if (worn > mostWorn) {
				best = slot;
				mostWorn = worn;
			}
		}

		return best;
	}

	static boolean hasMending(LocalPlayer player, ItemStack stack) {
		return ItemStats.level(player.registryAccess(), stack, Enchantments.MENDING) > 0;
	}

	@Override
	protected void onDeactivate() {
		pause = 0;
	}
}
