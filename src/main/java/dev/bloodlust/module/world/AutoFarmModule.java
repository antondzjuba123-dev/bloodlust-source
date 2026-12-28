package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.InventoryMoves;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Harvests ripe crops around you and plants the same thing again. One action per tick. */
public final class AutoFarmModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final int HEIGHT = 2;
	/** Seeds have to be picked up before they can be planted. After this long it gives up on a spot. */
	private static final int TICKS_TO_REPLANT = 600;
	/** A crop that comes back right away is one that the server protects. */
	private static final int TICKS_BEFORE_RETRY = 40;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 4, 1, 6, 1, " blocks"));
	public final BooleanSetting replant = add(new BooleanSetting("replant", "Plant again", true));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private final Map<BlockPos, Gap> gaps = new HashMap<>();
	/** Spots that were harvested a moment ago, and the tick from which they may be harvested again. */
	private final Map<BlockPos, Integer> resting = new HashMap<>();
	private int ticks;

	public AutoFarmModule() {
		super("auto_farm", "Auto Farm", "Harvests and replants", Category.WORLD, Icon.WHEAT);
		alsoKnownAs("AutoReplant");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		Level level = player.level();
		ticks++;
		gaps.entrySet().removeIf(gap -> ticks > gap.getValue().until || !level.getBlockState(gap.getKey()).isAir());
		resting.values().removeIf(until -> ticks > until);

		if (minecraft.gameMode == null || minecraft.screen != null || player.isUsingItem()
				|| minecraft.gameMode.isDestroying()) {
			return;
		}

		if (!plantOne(minecraft.gameMode, player)) {
			harvestOne(minecraft.gameMode, player);
		}
	}

	private void harvestOne(MultiPlayerGameMode gameMode, LocalPlayer player) {
		int reach = (int) Math.round(range.get());
		BlockPos center = player.blockPosition();

		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-reach, -HEIGHT, -reach),
				center.offset(reach, HEIGHT, reach))) {
			BlockState crop = player.level().getBlockState(pos);

			if (isRipe(crop) && !resting.containsKey(pos) && player.isWithinBlockInteractionRange(pos, 0)) {
				BlockPos spot = pos.immutable();
				gameMode.startDestroyBlock(spot, Direction.UP);
				player.swing(InteractionHand.MAIN_HAND);
				resting.put(spot, ticks + TICKS_BEFORE_RETRY);

				if (replant.get()) {
					gaps.put(spot, new Gap(crop.getBlock(), ticks + TICKS_TO_REPLANT));
				}

				return;
			}
		}
	}

	private static boolean isRipe(BlockState state) {
		return state.getBlock() instanceof CropBlock crop ? crop.isMaxAge(state)
				: state.getBlock() instanceof NetherWartBlock
						&& state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE;
	}

	private boolean plantOne(MultiPlayerGameMode gameMode, LocalPlayer player) {
		for (Map.Entry<BlockPos, Gap> gap : gaps.entrySet()) {
			BlockPos pos = gap.getKey();
			Block crop = gap.getValue().crop;

			if (player.isWithinBlockInteractionRange(pos.below(), 0)
					&& crop.defaultBlockState().canSurvive(player.level(), pos)
					&& plant(gameMode, player, crop.asItem(), pos)) {
				gaps.remove(pos);
				return true;
			}
		}

		return false;
	}

	/** Returns false if there are no seeds at hand yet. */
	private boolean plant(MultiPlayerGameMode gameMode, LocalPlayer player, Item seed, BlockPos pos) {
		int slot = find(player.getInventory(), seed);

		if (slot == NOT_FOUND || !Inventory.isHotbarSlot(slot) && !InventoryMoves.isReady(player)) {
			return false;
		}

		if (Inventory.isHotbarSlot(slot)) {
			hotbar.to(player, slot);
			click(gameMode, player, pos);
			hotbar.back(player);
			return true;
		}

		// The seeds trade places with the held item for a moment.
		int selected = player.getInventory().getSelectedSlot();
		InventoryMoves.swap(player, slot, selected);
		click(gameMode, player, pos);
		InventoryMoves.swap(player, slot, selected);
		return true;
	}

	private static void click(MultiPlayerGameMode gameMode, LocalPlayer player, BlockPos pos) {
		BlockHitResult ground = new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos.below(), false);

		if (gameMode.useItemOn(player, InteractionHand.MAIN_HAND, ground).consumesAction()) {
			player.swing(InteractionHand.MAIN_HAND);
		}
	}

	private static int find(Inventory inventory, Item seed) {
		for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
			if (inventory.getItem(slot).is(seed)) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	@Override
	protected void onDeactivate() {
		gaps.clear();
		resting.clear();
		hotbar.forget();
	}

	/** Where something was harvested, what it was, and until when it is worth waiting for seeds. */
	private record Gap(Block crop, int until) {
	}
}
