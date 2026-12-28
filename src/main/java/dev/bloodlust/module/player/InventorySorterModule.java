package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.InventoryMoves;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Tidies up when you open your inventory: equal items go together, and similar ones next to each other. One move per
 * tick, and only once each time you open it, so it never works against you. The hotbar stays as it is.
 */
public final class InventorySorterModule extends Module {
	/** The game lists similar items one after another. */
	private static final Comparator<ItemStack> ORDER = Comparator
			.comparingInt((ItemStack stack) -> BuiltInRegistries.ITEM.getId(stack.getItem()))
			.thenComparing(stack -> stack.getHoverName().getString())
			.thenComparingInt(ItemStack::getDamageValue)
			.thenComparingInt(stack -> -stack.getCount());

	/** Far more than it ever takes. Stops it from going on forever if the server undoes its moves. */
	private static final int MOST_MOVES = 200;

	public final BooleanSetting chests = add(new BooleanSetting("chests", "Sort chests too", false));

	private @Nullable Screen finished;
	private int moves;

	public InventorySorterModule() {
		super("inventory_sorter", "Inventory Sorter", "Tidies as you open it", Category.PLAYER, Icon.SORT);
		alsoKnownAs("AutoSort", "ChestSort");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Screen screen = Minecraft.getInstance().screen;

		if (!(screen instanceof AbstractContainerScreen<?> container)) {
			finished = null;
			moves = 0;
			return;
		}

		if (screen == finished || Minecraft.getInstance().gameMode == null
				|| container.getMenu() != player.containerMenu || !player.containerMenu.getCarried().isEmpty()) {
			return;
		}

		List<Slot> slots = slotsToSort(container);

		// The contents of a chest can arrive later than its window.
		if (slots.stream().anyMatch(Slot::hasItem)
				&& (moves++ >= MOST_MOVES || !merge(player, slots) && !order(player, slots))) {
			finished = screen;
			moves = 0;
		}
	}

	private List<Slot> slotsToSort(AbstractContainerScreen<?> screen) {
		AbstractContainerMenu menu = screen.getMenu();
		List<Slot> slots = List.of();

		if (screen instanceof InventoryScreen) {
			slots = menu.slots.subList(InventoryMenu.INV_SLOT_START, InventoryMenu.INV_SLOT_END);
		} else if (chests.get() && (menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu)
				&& screen.getTitle().getContents() instanceof TranslatableContents) {
			// A chest with a name of its own may be a menu that the server built, where every click does something.
			slots = menu.slots.subList(0, menu.slots.size() - Inventory.INVENTORY_SIZE);
		}

		// Clicking with or on a bundle puts things into it.
		return slots.stream().filter(slot -> !(slot.getItem().getItem() instanceof BundleItem)).toList();
	}

	/** Puts two stacks of the same item together. Returns false if there are none left. */
	private static boolean merge(LocalPlayer player, List<Slot> slots) {
		for (int i = 0; i < slots.size(); i++) {
			ItemStack stack = slots.get(i).getItem();

			if (stack.isEmpty() || stack.getCount() >= stack.getMaxStackSize()) {
				continue;
			}

			for (int j = i + 1; j < slots.size(); j++) {
				if (ItemStack.isSameItemSameComponents(slots.get(j).getItem(), stack)) {
					InventoryMoves.carry(player, player.containerMenu, slots.get(j).index, slots.get(i).index);
					return true;
				}
			}
		}

		return false;
	}

	/** Puts one stack where it belongs. Returns false if everything is in order. */
	private static boolean order(LocalPlayer player, List<Slot> slots) {
		List<ItemStack> wanted = slots.stream().map(Slot::getItem).filter(stack -> !stack.isEmpty()).sorted(ORDER).toList();

		for (int i = 0; i < wanted.size(); i++) {
			if (ItemStack.matches(slots.get(i).getItem(), wanted.get(i))) {
				continue;
			}

			for (int j = i + 1; j < slots.size(); j++) {
				if (slots.get(j).getItem() == wanted.get(i)) {
					InventoryMoves.carry(player, player.containerMenu, slots.get(j).index, slots.get(i).index);
					return true;
				}
			}
		}

		return false;
	}

	@Override
	protected void onDeactivate() {
		finished = null;
		moves = 0;
	}
}
