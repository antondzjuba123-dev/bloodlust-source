package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.InventoryMoves;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Chooses what is in your off hand: a totem when you are low, falling from high up or gliding, and otherwise the item
 * you picked. When Auto Totem is on and replaces other items, it already decides and this module stays out of the way.
 */
public final class AutoOffhandModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final int TICKS_BETWEEN_TRIES = 4;
	private static final int LONGEST_WAIT = 40;
	private static final int MOST_DOUBLINGS = 4;
	/** Health has to be this much above the limit before the totem makes room again, so the swap does not flicker. */
	private static final double HEALTH_MARGIN = 4;

	public final NumberSetting health = add(new NumberSetting("health", "Totem when health is", 10, 1, 19, 1, " of 20"));
	public final NumberSetting fall = add(new NumberSetting("fall", "Totem when falling from", 10, 3, 50, 1, " blocks"));
	public final ModeSetting<OffhandItem> otherwise =
			add(new ModeSetting<>("otherwise", "Otherwise hold", OffhandItem.SHIELD));

	private final AutoTotemModule autoTotem;
	private int wait;
	private int failures;
	private boolean tried;
	private boolean low;

	public AutoOffhandModule(AutoTotemModule autoTotem) {
		super("auto_offhand", "Auto Offhand", "Picks what your off hand holds", Category.COMBAT, Icon.HAND);
		this.autoTotem = autoTotem;
		alsoKnownAs("OffhandSwitch");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (wait > 0) {
			wait--;
		}

		// Auto Totem puts a totem back whenever something else is in the off hand, so the two would swap forever.
		if (autoTotem.isActive() && autoTotem.replace.get()) {
			return;
		}

		updateLow(player);
		boolean usingOffHand = player.isUsingItem() && player.getUsedItemHand() == InteractionHand.OFF_HAND;

		if (wait > 0 || usingOffHand || !InventoryMoves.isReady(player)) {
			return;
		}

		Predicate<ItemStack> wanted = wanted(player);

		if (wanted.test(player.getOffhandItem())) {
			failures = 0;
			tried = false;
			return;
		}

		int slot = find(player.getInventory(), wanted);

		if (slot == NOT_FOUND) {
			return;
		}

		// Still not there after an earlier swap: the server did not take it. Slow down instead of clicking every tick.
		if (tried) {
			failures = Math.min(failures + 1, MOST_DOUBLINGS);
		}

		InventoryMoves.swap(player, slot, Inventory.SLOT_OFFHAND);
		tried = true;
		wait = Math.min(LONGEST_WAIT, TICKS_BETWEEN_TRIES << failures);
	}

	private void updateLow(LocalPlayer player) {
		double current = player.getHealth() + player.getAbsorptionAmount();

		if (current <= health.get()) {
			low = true;
		} else if (current > health.get() + HEALTH_MARGIN) {
			low = false;
		}
	}

	/** The item that should be in the off hand now. */
	private Predicate<ItemStack> wanted(LocalPlayer player) {
		boolean danger = low || player.isFallFlying() || !player.onGround() && player.fallDistance >= fall.get();

		if (danger && (isTotem(player.getOffhandItem())
				|| find(player.getInventory(), AutoOffhandModule::isTotem) != NOT_FOUND)) {
			return AutoOffhandModule::isTotem;
		}

		return otherwise.get()::matches;
	}

	private static int find(Inventory inventory, Predicate<ItemStack> wanted) {
		for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
			if (wanted.test(inventory.getItem(slot))) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	private static boolean isTotem(ItemStack stack) {
		return stack.has(DataComponents.DEATH_PROTECTION);
	}

	@Override
	protected void onDeactivate() {
		wait = 0;
		failures = 0;
		tried = false;
		low = false;
	}
}
