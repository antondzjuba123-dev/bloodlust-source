package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.InventoryMoves;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Uses bone meal on crops and saplings around you that can still grow. */
public final class AutoBonemealModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final double MILLIS_PER_TICK = 50;
	/** The block takes a moment to change, and bone meal can fail. Until then the spot is left alone. */
	private static final int TICKS_BEFORE_RETRY = 6;
	/** Looking at every block in range is not free, so an empty search is not repeated right away. */
	private static final int TICKS_BETWEEN_SCANS = 5;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 4, 1, 6, 1, " blocks"));
	public final NumberSetting delay = add(new NumberSetting("delay", "Wait between uses", 250, 50, 2000, 50, " ms"));
	public final MultiSetting<BonemealTarget> targets = add(new MultiSetting<>("targets", "Feed", BonemealTarget.class,
			EnumSet.allOf(BonemealTarget.class)));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	/** Spots that were fed a moment ago, and the tick from which they may be fed again. */
	private final Map<BlockPos, Integer> resting = new HashMap<>();
	private int ticks;
	private int pause;

	public AutoBonemealModule() {
		super("auto_bonemeal", "Auto Bonemeal", "Grows crops and saplings with bone meal", Category.PLAYER, Icon.BONE);
		alsoKnownAs("BoneMeal", "AutoFertilize");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		ticks++;
		resting.values().removeIf(until -> ticks > until);

		if (pause > 0) {
			pause--;
			return;
		}

		if (minecraft.gameMode == null || minecraft.screen != null || player.isUsingItem()
				|| minecraft.gameMode.isDestroying() || targets.get().isEmpty()) {
			return;
		}

		int slot = findBoneMeal(player.getInventory());

		if (slot == NOT_FOUND || !Inventory.isHotbarSlot(slot) && !InventoryMoves.isReady(player)) {
			return;
		}

		BlockPos target = findTarget(player);

		if (target == null) {
			pause = TICKS_BETWEEN_SCANS;
			return;
		}

		feed(minecraft.gameMode, player, slot, target);
		resting.put(target, ticks + TICKS_BEFORE_RETRY);
		pause = Math.max(0, (int) Math.round(delay.get() / MILLIS_PER_TICK) - 1);
	}

	/** The closest plant in reach that bone meal still does something to. */
	private @Nullable BlockPos findTarget(LocalPlayer player) {
		Level level = player.level();
		int reach = (int) Math.round(range.get());
		BlockPos center = player.blockPosition();
		BlockPos best = null;
		double bestDistance = Double.MAX_VALUE;

		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-reach, -reach, -reach), center.offset(reach, reach, reach))) {
			BlockState state = level.getBlockState(pos);
			Block block = state.getBlock();

			if (!(block instanceof BonemealableBlock growable) || resting.containsKey(pos)
					|| targets.get().stream().noneMatch(target -> target.contains(block))) {
				continue;
			}

			double distance = player.distanceToSqr(Vec3.atCenterOf(pos));

			if (distance < bestDistance && player.isWithinBlockInteractionRange(pos, 0)
					&& growable.isValidBonemealTarget(level, pos, state)) {
				best = pos.immutable();
				bestDistance = distance;
			}
		}

		return best;
	}

	private void feed(MultiPlayerGameMode gameMode, LocalPlayer player, int slot, BlockPos pos) {
		if (Inventory.isHotbarSlot(slot)) {
			hotbar.to(player, slot);
			click(gameMode, player, pos);
			hotbar.back(player);
			return;
		}

		// The bone meal trades places with the held item for a moment.
		int selected = player.getInventory().getSelectedSlot();
		InventoryMoves.swap(player, slot, selected);
		click(gameMode, player, pos);
		InventoryMoves.swap(player, slot, selected);
	}

	private static void click(MultiPlayerGameMode gameMode, LocalPlayer player, BlockPos pos) {
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);

		if (gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit).consumesAction()) {
			player.swing(InteractionHand.MAIN_HAND);
		}
	}

	/** Prefers the hotbar, because nothing has to be moved there. */
	private static int findBoneMeal(Inventory inventory) {
		for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
			if (inventory.getItem(slot).is(Items.BONE_MEAL)) {
				return slot;
			}
		}

		return NOT_FOUND;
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
		resting.clear();
		hotbar.forget();
		pause = 0;
	}
}
