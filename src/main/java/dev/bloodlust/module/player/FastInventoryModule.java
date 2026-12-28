package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/** Hold Shift and the left button and sweep over items to move all of them, instead of clicking each one. */
public final class FastInventoryModule extends Module {
	private @Nullable Slot last;
	private boolean sweeping;

	public FastInventoryModule() {
		super("fast_inventory", "Fast Inventory", "Shift-sweep to move items", Category.PLAYER, Icon.GRAB);
	}

	/** Called every frame while a window with slots is open. */
	public void onHover(AbstractContainerMenu menu, @Nullable Slot hovered) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;

		if (!isActive() || player == null || minecraft.gameMode == null || !minecraft.hasShiftDown()
				|| !minecraft.mouseHandler.isLeftPressed() || player.containerMenu != menu || !menu.getCarried().isEmpty()
				|| minecraft.screen instanceof CreativeModeInventoryScreen) {
			sweeping = false;
			last = null;
			return;
		}

		// The game moves the first item itself, because that is a normal click.
		if (!sweeping) {
			sweeping = true;
			last = hovered;
			return;
		}

		if (hovered != null && hovered != last) {
			last = hovered;

			if (hovered.hasItem() && hovered.mayPickup(player)) {
				minecraft.gameMode.handleInventoryMouseClick(menu.containerId, hovered.index, 0, ClickType.QUICK_MOVE, player);
			}
		}
	}

	@Override
	protected void onDeactivate() {
		sweeping = false;
		last = null;
	}
}
