package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.WorldShapes;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Mine one block of a vein or a tree trunk, and it mines the rest that you can reach, at your normal speed. Sneaking,
 * changing the item in your hand or opening a menu stops it. Logs without natural leaves are left alone, because they
 * are more likely to be a house than a tree.
 */
public final class VeinMinerModule extends Module {
	private static final Set<OreGroup> ORES = EnumSet.range(OreGroup.DIAMOND, OreGroup.QUARTZ);
	/** How long to wait for you to step closer when the rest of the vein is out of reach. */
	private static final int PATIENCE_TICKS = 60;
	private static final float LINE_WIDTH = 2;

	public final MultiSetting<VeinKind> kinds = add(new MultiSetting<>("kinds", "Mine", VeinKind.class,
			EnumSet.allOf(VeinKind.class)));
	public final NumberSetting limit = add(new NumberSetting("limit", "At most", 64, 8, 256, 8, " blocks"));

	private final Set<BlockPos> vein = new LinkedHashSet<>();
	private @Nullable Object family;
	private @Nullable BlockPos current;
	private Item tool = Items.AIR;
	private int waited;
	private final WorldShapes shapes = new WorldShapes();
	/** Whether the vein changed since its boxes were put together. */
	private boolean outdated;
	private int builtColor;

	public VeinMinerModule() {
		super("vein_miner", "Vein Miner", "Mines the whole vein", Category.WORLD, Icon.VEIN);
		alsoKnownAs("TreeCapitator");
	}

	/** Whether there is something left to mine. The tool has to stay in the hand until then. */
	boolean isBusy() {
		return !vein.isEmpty() && isActive();
	}

	/** While this is true, the mouse button must not stop the mining. */
	public boolean isMining() {
		return current != null && isActive();
	}

	/** Called whenever the player breaks a block, right before it is gone. That includes the ones broken from here. */
	public void onBlockBroken(LocalPlayer player, BlockPos pos) {
		if (!isActive() || isMining() || player.isShiftKeyDown()) {
			return;
		}

		Object broken = familyOf(player.level().getBlockState(pos));

		// Digging through stone to get to the rest of a vein must not make it forget the vein.
		if (broken != null) {
			stop();
			family = broken;
			tool = player.getMainHandItem().getItem();
			collect(player.level(), pos);
		}
	}

	/** Finds everything that hangs together with this block, corners included. */
	private void collect(Level level, BlockPos start) {
		Set<BlockPos> seen = new LinkedHashSet<>(Set.of(start.immutable()));
		Deque<BlockPos> open = new ArrayDeque<>(seen);

		while (!open.isEmpty() && seen.size() <= limit.get()) {
			BlockPos from = open.poll();

			for (BlockPos near : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
				if (seen.size() <= limit.get() && family.equals(familyOf(level.getBlockState(near)))
						&& seen.add(near.immutable())) {
					open.add(near.immutable());
				}
			}
		}

		if (family instanceof Block && seen.stream().noneMatch(log -> touchesCrown(level, log))) {
			return;
		}

		seen.remove(start);
		vein.addAll(seen);
		outdated = true;
	}

	/** Leaves that somebody placed are marked as such by the game. The trees of the Nether have wart blocks instead. */
	private static boolean touchesCrown(Level level, BlockPos log) {
		for (Direction side : Direction.values()) {
			BlockState near = level.getBlockState(log.relative(side));

			if (near.is(BlockTags.WART_BLOCKS)
					|| near.getBlock() instanceof LeavesBlock && !near.getValue(LeavesBlock.PERSISTENT)) {
				return true;
			}
		}

		return false;
	}

	/** Blocks with the same family belong to one vein: ores whatever stone they are in, and trunks of one kind of tree. */
	private @Nullable Object familyOf(BlockState block) {
		if (kinds.isSelected(VeinKind.TREES) && block.is(BlockTags.LOGS)) {
			return block.getBlock();
		}

		if (kinds.isSelected(VeinKind.ORES)) {
			return ORES.stream().filter(group -> group.contains(block.getBlock())).findFirst().orElse(null);
		}

		return null;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (vein.isEmpty() || player.isUsingItem()) {
			return;
		}

		if (minecraft.gameMode == null || minecraft.level == null || minecraft.screen != null || player.isShiftKeyDown()
				|| !player.getMainHandItem().is(tool)) {
			stop();
			return;
		}

		outdated |= vein.removeIf(pos -> !family.equals(familyOf(player.level().getBlockState(pos))));
		current = next(player);

		if (current == null) {
			if (vein.isEmpty() || waited++ >= PATIENCE_TICKS) {
				stop();
			}

			return;
		}

		waited = 0;
		Direction side = Direction.getApproximateNearest(player.getEyePosition().subtract(Vec3.atCenterOf(current)));

		if (minecraft.gameMode.continueDestroyBlock(current, side)) {
			minecraft.level.addBreakingBlockEffect(current, side);
			player.swing(InteractionHand.MAIN_HAND);
		}
	}

	/** Finishes the block it is at before it goes for the closest of the others. */
	private @Nullable BlockPos next(LocalPlayer player) {
		if (current != null && vein.contains(current) && player.isWithinBlockInteractionRange(current, 0)) {
			return current;
		}

		return vein.stream().filter(pos -> player.isWithinBlockInteractionRange(pos, 0))
				.min(Comparator.comparingDouble(pos -> pos.distToCenterSqr(player.getEyePosition()))).orElse(null);
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		int color = Theme.highlight();

		if (outdated || color != builtColor) {
			outdated = false;
			builtColor = color;
			shapes.clear();
			GizmoStyle style = GizmoStyle.stroke(color, LINE_WIDTH);

			for (BlockPos pos : vein) {
				AABB box = new AABB(pos);
				shapes.group(box);
				shapes.box(box, style);
			}
		}

		shapes.draw(camera, true);
	}

	private void stop() {
		vein.clear();
		outdated = true;
		family = null;
		current = null;
		waited = 0;
	}

	@Override
	protected void onDeactivate() {
		stop();
	}
}
