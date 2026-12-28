package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.InventoryMoves;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.MultiSetting;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Throws junk out of your inventory, but never out of your hotbar. It lands behind you, so that you don't walk into it
 * and pick it up again.
 */
public final class AutoDropModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final int TICKS_BETWEEN_STACKS = 5;

	public final MultiSetting<JunkKind> kinds = add(new MultiSetting<>("kinds", "Throw away", JunkKind.class,
			EnumSet.of(JunkKind.STONE, JunkKind.DIRT, JunkKind.BAD_FOOD)));
	public final BooleanSetting keepStack = add(new BooleanSetting("keep_stack", "Keep one stack of each", true));

	private int pause;

	public AutoDropModule() {
		super("auto_drop", "Auto Drop", "Throws out your junk", Category.PLAYER, Icon.TRASH);
		alsoKnownAs("InventoryCleaner", "InventoryManager");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (pause > 0) {
			pause--;
			return;
		}

		if (Minecraft.getInstance().screen != null || player.hasInfiniteMaterials() || !InventoryMoves.isReady(player)) {
			return;
		}

		int slot = findJunk(player.getInventory());

		if (slot != NOT_FOUND) {
			pause = TICKS_BETWEEN_STACKS;
			throwBehind(player, slot);
		}
	}

	private int findJunk(Inventory inventory) {
		Set<Item> kept = new HashSet<>();

		for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (Inventory.isHotbarSlot(slot)) {
				kept.add(stack.getItem());
			} else if (isJunk(stack) && !(keepStack.get() && kept.add(stack.getItem()))) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	/** Something with a name was kept for a reason. */
	private boolean isJunk(ItemStack stack) {
		return !stack.isEmpty() && !stack.has(DataComponents.CUSTOM_NAME)
				&& kinds.get().stream().anyMatch(kind -> kind.contains(stack.getItem()));
	}

	/** Items fly where the server thinks you look. It hears of a look over the shoulder that never shows on screen. */
	private static void throwBehind(LocalPlayer player, int slot) {
		sendLook(player, player.getYRot() + 180, 0);
		InventoryMoves.throwAway(player, slot);
		sendLook(player, player.getYRot(), player.getXRot());
	}

	private static void sendLook(LocalPlayer player, float yaw, float pitch) {
		player.connection.send(new ServerboundMovePlayerPacket.Rot(yaw, pitch, player.onGround(),
				player.horizontalCollision));
	}

	@Override
	protected void onDeactivate() {
		pause = 0;
	}
}
