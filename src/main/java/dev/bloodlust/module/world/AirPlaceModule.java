package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

/**
 * Places a block in the air where you look, with nothing to click on, while you hold the use button. The game is told
 * you clicked on an empty spot, and the block goes there. Many servers refuse this, and then nothing appears.
 */
public final class AirPlaceModule extends Module {
	/** The same wait the game has between two uses. */
	private static final int TICKS_BETWEEN_BLOCKS = 4;

	public final NumberSetting distance = add(new NumberSetting("distance", "Distance", 4, 1, 6, 1, " blocks"));

	private int untilNext;

	public AirPlaceModule() {
		super("air_place", "Air Place", "Place blocks in thin air", Category.WORLD, Icon.BLOCKS);
		alsoKnownAs("AirPlacer", "NoBlockPlace");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (untilNext > 0) {
			untilNext--;
		}

		boolean aimingAtNothing = minecraft.hitResult == null || minecraft.hitResult.getType() == HitResult.Type.MISS;

		if (untilNext > 0 || minecraft.gameMode == null || minecraft.screen != null || !aimingAtNothing
				|| !minecraft.options.keyUse.isDown() || player.isHandsBusy() || player.isUsingItem()) {
			return;
		}

		InteractionHand hand = blockHand(player);

		if (hand == null) {
			return;
		}

		Vec3 look = player.getViewVector(1);
		Vec3 target = player.getEyePosition().add(look.scale(distance.get()));
		BlockPos pos = BlockPos.containing(target);
		BlockItem item = (BlockItem) player.getItemInHand(hand).getItem();

		if (!player.level().getBlockState(pos).canBeReplaced()
				|| !player.level().isUnobstructed(item.getBlock().defaultBlockState(), pos,
						CollisionContext.placementContext(player))) {
			return;
		}

		untilNext = TICKS_BETWEEN_BLOCKS;
		// The side facing you, as if you clicked on the front of a block that is not there.
		Direction face = Direction.getApproximateNearest(look.x, look.y, look.z).getOpposite();
		boolean success = minecraft.gameMode.useItemOn(player, hand,
				new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false)).consumesAction();

		if (success) {
			player.swing(hand);
		}
	}

	/** The hand that holds a block, the main one first. */
	private static @Nullable InteractionHand blockHand(LocalPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);

			if (stack.getItem() instanceof BlockItem) {
				return hand;
			}
		}

		return null;
	}

	@Override
	protected void onDeactivate() {
		untilNext = 0;
	}

	@Override
	protected void onWorldLeft() {
		untilNext = 0;
	}
}
