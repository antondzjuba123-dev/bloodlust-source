package dev.bloodlust.module.world;

import dev.bloodlust.module.HotbarSwitch;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Places blocks from the hotbar the way a click would. All modules that build share this. */
public final class BlockPlacer {
	public static final int NOT_FOUND = -1;
	/** Obsidian and everything tougher survives any explosion in the game. */
	private static final float BLAST_PROOF = 600;

	private BlockPlacer() {
	}

	/** Places the block in this hotbar slot. Returns false if there is nothing to build against or the game refuses. */
	public static boolean place(LocalPlayer player, BlockPos pos, HotbarSwitch hotbar, int slot) {
		if (slot == NOT_FOUND || Minecraft.getInstance().gameMode == null) {
			return false;
		}

		for (Direction side : Direction.values()) {
			BlockPos neighbor = pos.relative(side);
			Direction face = side.getOpposite();

			if (canBuildAgainst(player.level(), neighbor, face)) {
				Vec3 point = Vec3.atCenterOf(neighbor).add(Vec3.atLowerCornerOf(face.getUnitVec3i()).scale(0.5));
				hotbar.to(player, slot);
				boolean success = Minecraft.getInstance().gameMode.useItemOn(player, InteractionHand.MAIN_HAND,
						new BlockHitResult(point, face, neighbor, false)).consumesAction();
				hotbar.back(player);

				if (success) {
					player.swing(InteractionHand.MAIN_HAND);
				}

				return success;
			}
		}

		return false;
	}

	public static boolean isOpen(Level level, BlockPos pos) {
		return level.getBlockState(pos).canBeReplaced();
	}

	/** Clicking on a chest or a crafting table would open it instead of placing a block. */
	private static boolean canBuildAgainst(Level level, BlockPos pos, Direction face) {
		BlockState state = level.getBlockState(pos);
		return !state.canBeReplaced() && state.isFaceSturdy(level, pos, face) && !state.hasBlockEntity()
				&& state.getMenuProvider(level, pos) == null;
	}

	/** The held item if it fits, otherwise the first one in the hotbar that does. */
	public static int find(LocalPlayer player, Predicate<ItemStack> wanted) {
		Inventory inventory = player.getInventory();

		if (wanted.test(inventory.getSelectedItem())) {
			return inventory.getSelectedSlot();
		}

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			if (wanted.test(inventory.getItem(slot))) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	public static int findFullBlock(LocalPlayer player) {
		return find(player, stack -> isFullBlock(player, stack));
	}

	/** Sand would fall down, and a chest is too good to walk on. */
	public static boolean isFullBlock(LocalPlayer player, ItemStack stack) {
		if (!(stack.getItem() instanceof BlockItem item) || item.getBlock() instanceof FallingBlock) {
			return false;
		}

		BlockState state = item.getBlock().defaultBlockState();
		return !state.hasBlockEntity() && state.isCollisionShapeFullBlock(player.level(), player.blockPosition());
	}

	public static boolean isBlastProof(Block block) {
		return block.getExplosionResistance() >= BLAST_PROOF;
	}
}
