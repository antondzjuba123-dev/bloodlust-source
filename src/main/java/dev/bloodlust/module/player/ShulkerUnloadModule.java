package dev.bloodlust.module.player;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Empties the shulker box in your hand without making you place it yourself: it sets the box down next to you, opens
 * it, takes everything out, breaks it and picks it up again. The box ends up in your inventory, empty.
 */
public final class ShulkerUnloadModule extends Module {
	private static final double MILLIS_PER_TICK = 50;
	/** Holding the box this long first means that scrolling past it in your hotbar does nothing. */
	private static final int TICKS_TO_HOLD = 10;
	private static final int TICKS_TO_APPEAR = 20;
	private static final int TICKS_TO_OPEN = 60;
	private static final int TICKS_BETWEEN_OPEN_TRIES = 10;
	private static final int TICKS_TO_FILL = 20;
	private static final int TICKS_TO_BREAK = 400;
	private static final int TICKS_TO_PICK_UP = 100;
	private static final int NONE = -1;

	public final BooleanSetting sneakOnly = add(new BooleanSetting("sneak_only", "Only while sneaking", true));
	public final NumberSetting delay = add(new NumberSetting("delay", "Wait between items", 100, 50, 500, 50, " ms"));
	public final BooleanSetting breakIt = add(new BooleanSetting("break_it", "Pick the box up again", true));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private Step step = Step.IDLE;
	private BlockPos spot = BlockPos.ZERO;
	private int holding;
	private int timer;
	private int nextSlot;
	private int shulkersWithoutBox;
	private boolean tookSomething;
	private boolean full;
	/** Set when something went wrong, so the same box is not started over and over. */
	private boolean skip;
	/** Set when the inventory was full, so that a box that is still full is left alone until there is space. */
	private boolean needsRoom;

	public ShulkerUnloadModule() {
		super("shulker_unload", "Shulker Unload", "Empties the shulker box you hold", Category.PLAYER, Icon.PACKAGE);
		alsoKnownAs("ShulkerLooter", "ShulkerEmpty");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		MultiPlayerGameMode gameMode = minecraft.gameMode;

		if (gameMode == null) {
			reset();
			return;
		}

		switch (step) {
			case IDLE -> waitForBox(minecraft, gameMode, player);
			case PLACED -> waitForBlock(player);
			case OPENING -> open(gameMode, player);
			case LOOTING -> loot(gameMode, player);
			case BREAKING -> breakBox(minecraft, gameMode, player);
			case PICKING_UP -> pickUp(player);
		}
	}

	private void waitForBox(Minecraft minecraft, MultiPlayerGameMode gameMode, LocalPlayer player) {
		if (!isFilledBox(player.getMainHandItem())) {
			skip = false;
			holding = 0;
			return;
		}

		if (needsRoom) {
			needsRoom = !hasRoom(player.getInventory());
		}

		if (skip || needsRoom || minecraft.screen != null || player.isUsingItem() || sneakOnly.get() && !player.isShiftKeyDown()
				|| ++holding < TICKS_TO_HOLD) {
			return;
		}

		holding = 0;
		BlockPos ground = findGround(player);

		if (ground == null || !place(gameMode, player, ground)) {
			skip = true;
			Bloodlust.toasts().warn("Shulker Unload", "There is no free spot next to you");
			return;
		}

		player.swing(InteractionHand.MAIN_HAND);
		spot = ground.above();
		shulkersWithoutBox = countBoxes(player.getInventory());
		timer = TICKS_TO_APPEAR;
		step = Step.PLACED;
	}

	private static boolean place(MultiPlayerGameMode gameMode, LocalPlayer player, BlockPos ground) {
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(ground).add(0, 0.5, 0), Direction.UP, ground, false);
		return gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit).consumesAction();
	}

	private void waitForBlock(LocalPlayer player) {
		if (player.level().getBlockState(spot).getBlock() instanceof ShulkerBoxBlock) {
			timer = TICKS_TO_OPEN;
			step = Step.OPENING;
		} else if (--timer <= 0) {
			fail("The shulker box could not be placed");
		}
	}

	private void open(MultiPlayerGameMode gameMode, LocalPlayer player) {
		if (player.containerMenu instanceof ShulkerBoxMenu) {
			nextSlot = 0;
			tookSomething = false;
			full = false;
			timer = TICKS_TO_FILL;
			step = Step.LOOTING;
			return;
		}

		if (timer <= 0) {
			// Sneaking with something in the off hand stops a box from opening. Either way, get the box back.
			Bloodlust.toasts().warn("Shulker Unload", "The box would not open. Keep your off hand empty");
			timer = TICKS_TO_BREAK;
			step = breakIt.get() ? Step.BREAKING : Step.IDLE;
			return;
		}

		if (timer % TICKS_BETWEEN_OPEN_TRIES == 0) {
			BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(spot), Direction.UP, spot, false);

			if (gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit).consumesAction()) {
				player.swing(InteractionHand.MAIN_HAND);
			}
		}

		timer--;
	}

	private void loot(MultiPlayerGameMode gameMode, LocalPlayer player) {
		AbstractContainerMenu menu = player.containerMenu;

		if (!(menu instanceof ShulkerBoxMenu)) {
			finishLooting(player);
			return;
		}

		if (timer > 0) {
			timer--;
			return;
		}

		int size = menu.slots.size() - Inventory.INVENTORY_SIZE;

		while (nextSlot < size && !menu.slots.get(nextSlot).hasItem()) {
			nextSlot++;
		}

		if (nextSlot >= size) {
			finishLooting(player);
			return;
		}

		gameMode.handleInventoryMouseClick(menu.containerId, nextSlot, 0, ClickType.QUICK_MOVE, player);
		tookSomething = true;

		// The click is carried out on the client right away. If the item is still there, nothing could take it.
		if (menu.slots.get(nextSlot).hasItem()) {
			full = true;
			finishLooting(player);
			return;
		}

		nextSlot++;
		timer = Math.max(0, (int) Math.round(delay.get() / MILLIS_PER_TICK) - 1);
	}

	private void finishLooting(LocalPlayer player) {
		if (player.containerMenu instanceof ShulkerBoxMenu) {
			player.closeContainer();
		}

		if (full) {
			Bloodlust.toasts().warn("Shulker Unload", "Your inventory is full");
		}

		needsRoom = full;
		timer = TICKS_TO_BREAK;
		step = breakIt.get() ? Step.BREAKING : Step.IDLE;
	}

	private void breakBox(Minecraft minecraft, MultiPlayerGameMode gameMode, LocalPlayer player) {
		BlockState state = player.level().getBlockState(spot);

		if (!(state.getBlock() instanceof ShulkerBoxBlock)) {
			timer = TICKS_TO_PICK_UP;
			step = Step.PICKING_UP;
			return;
		}

		if (--timer <= 0) {
			fail("The shulker box would not break");
			return;
		}

		if (minecraft.screen != null) {
			return;
		}

		hotbar.to(player, fastestTool(player, state));
		gameMode.continueDestroyBlock(spot, Direction.UP);
		player.swing(InteractionHand.MAIN_HAND);
	}

	private void pickUp(LocalPlayer player) {
		if (countBoxes(player.getInventory()) > shulkersWithoutBox) {
			hotbar.back(player);
			step = Step.IDLE;
		} else if (--timer <= 0) {
			fail("Pick up the shulker box yourself");
		}
	}

	/** Gives up. A box that was already set down stays where it is. */
	private void fail(String reason) {
		Bloodlust.toasts().warn("Shulker Unload", reason);
		skip = true;
		hotbar.forget();
		holding = 0;
		step = Step.IDLE;
	}

	private static int fastestTool(LocalPlayer player, BlockState state) {
		Inventory inventory = player.getInventory();
		int best = inventory.getSelectedSlot();
		float bestSpeed = inventory.getItem(best).getDestroySpeed(state);

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			float speed = inventory.getItem(slot).getDestroySpeed(state);

			if (speed > bestSpeed) {
				best = slot;
				bestSpeed = speed;
			}
		}

		return best;
	}

	/** The free spot next to you where the box goes, preferring the one you look at. */
	private static @Nullable BlockPos findGround(LocalPlayer player) {
		Level level = player.level();
		BlockPos feet = player.blockPosition();
		Vec3 facing = Vec3.directionFromRotation(0, player.getYRot());

		List<BlockPos> candidates = new ArrayList<>();

		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				if (x != 0 || z != 0) {
					candidates.add(feet.offset(x, -1, z));
				}
			}
		}

		// Next to you before diagonal, and the side you face before the others.
		candidates.sort(Comparator.comparingDouble(pos -> (pos.getX() != feet.getX() && pos.getZ() != feet.getZ() ? 10 : 0)
				- facing.x * (pos.getX() - feet.getX()) - facing.z * (pos.getZ() - feet.getZ())));

		for (BlockPos ground : candidates) {
			BlockPos target = ground.above();

			if (level.getBlockState(target).isAir() && level.getBlockState(target.above()).isAir()
					&& level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)
					&& !player.getBoundingBox().intersects(new AABB(target))
					&& player.isWithinBlockInteractionRange(ground, 0)) {
				return ground;
			}
		}

		return null;
	}

	private static boolean isFilledBox(ItemStack stack) {
		ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
		return stack.is(ItemTags.SHULKER_BOXES) && contents != null && contents.nonEmptyStream().findAny().isPresent();
	}

	private static boolean hasRoom(Inventory inventory) {
		for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
			if (inventory.getItem(slot).isEmpty()) {
				return true;
			}
		}

		return false;
	}

	private static int countBoxes(Inventory inventory) {
		int count = 0;

		for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
			if (inventory.getItem(slot).is(ItemTags.SHULKER_BOXES)) {
				count++;
			}
		}

		return count;
	}

	@Override
	protected void onDeactivate() {
		reset();
	}

	@Override
	protected void onWorldLeft() {
		reset();
	}

	private void reset() {
		step = Step.IDLE;
		holding = 0;
		timer = 0;
		skip = false;
		needsRoom = false;
		hotbar.forget();
	}

	private enum Step {
		IDLE,
		/** The box was set down, and the client waits to see it. */
		PLACED,
		OPENING,
		LOOTING,
		BREAKING,
		PICKING_UP
	}
}
