package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ShulkerBoxMenu;

/**
 * Shift-clicks everything out of a chest, barrel or shulker box you open, one slot at a time. Ender chests are left
 * alone, because what is in there already belongs to you.
 */
public final class ChestLooterModule extends Module {
	private static final double MILLIS_PER_TICK = 50;
	private static final String ENDER_CHEST = "container.enderchest";
	private static final int NONE = -1;

	public final NumberSetting delay = add(new NumberSetting("delay", "Wait between items", 100, 50, 500, 50, " ms"));
	public final BooleanSetting close = add(new BooleanSetting("close", "Close when empty", true));
	public final BooleanSetting skipNamed = add(new BooleanSetting("skip_named", "Skip named chests", true));

	private int container = NONE;
	private int nextSlot;
	private int wait;
	private boolean tookSomething;

	public ChestLooterModule() {
		super("chest_looter", "Chest Looter", "Empties chests you open", Category.PLAYER, Icon.PACKAGE_OPEN);
		alsoKnownAs("ChestStealer", "Stealer", "AutoLoot");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.gameMode == null || !(minecraft.screen instanceof AbstractContainerScreen<?> screen)
				|| !isLootable(screen)) {
			container = NONE;
			return;
		}

		AbstractContainerMenu menu = screen.getMenu();

		if (menu.containerId != container) {
			container = menu.containerId;
			nextSlot = 0;
			tookSomething = false;
			wait = ticksBetweenItems();
		}

		// The contents can arrive later than the window, so an empty chest is simply looked at again.
		int size = menu.slots.size() - Inventory.INVENTORY_SIZE;
		boolean empty = isEmpty(menu, size);

		if (wait > 0) {
			wait--;
		} else if (empty && tookSomething && close.get()) {
			player.closeContainer();
		} else if (!empty) {
			takeNext(minecraft, player, menu, size);
		}
	}

	/** Goes through every slot once, so anything you put back afterwards stays there. */
	private void takeNext(Minecraft minecraft, LocalPlayer player, AbstractContainerMenu menu, int size) {
		while (nextSlot < size && !menu.slots.get(nextSlot).hasItem()) {
			nextSlot++;
		}

		if (nextSlot < size) {
			minecraft.gameMode.handleInventoryMouseClick(menu.containerId, nextSlot++, 0, ClickType.QUICK_MOVE, player);
			tookSomething = true;
			wait = ticksBetweenItems() - 1;
		}
	}

	private int ticksBetweenItems() {
		return (int) Math.round(delay.get() / MILLIS_PER_TICK);
	}

	private static boolean isEmpty(AbstractContainerMenu menu, int size) {
		return menu.slots.subList(0, size).stream().noneMatch(slot -> slot.hasItem());
	}

	private boolean isLootable(AbstractContainerScreen<?> screen) {
		if (!(screen.getMenu() instanceof ChestMenu || screen.getMenu() instanceof ShulkerBoxMenu)) {
			return false;
		}

		// Chests without a name use a translated title. Servers build their menus out of chests with other titles.
		Component title = screen.getTitle();
		return title.getContents() instanceof TranslatableContents name
				? !name.getKey().equals(ENDER_CHEST)
				: !skipNamed.get();
	}

	@Override
	protected void onDeactivate() {
		container = NONE;
	}
}
