package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.TextSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Mines everything around you, closest first, at your normal speed. */
public final class NukerModule extends Module {
	private static final int MAX_INSTANT_PER_TICK = 5;
	private static final int MAX_NAMES_LENGTH = 120;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 4, 1, 6, 1, " blocks"));
	public final BooleanSetting keepFloor = add(new BooleanSetting("keep_floor", "Keep the ground you stand on", true));
	public final BooleanSetting spareStorage = add(new BooleanSetting("spare_storage", "Spare chests and machines", true));
	public final TextSetting only = add(new TextSetting("only", "Only these blocks", "", "All, or for example: stone, dirt",
			MAX_NAMES_LENGTH));

	private @Nullable BlockPos current;

	public NukerModule() {
		super("nuker", "Nuker", "Mines all around you", Category.WORLD, Icon.TORNADO);
	}

	/** While this is true, the mouse button must not stop the mining. */
	public boolean isMining() {
		return current != null && isActive();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.gameMode == null || minecraft.level == null || minecraft.screen != null || player.isUsingItem()
				|| minecraft.options.keyAttack.isDown()) {
			current = null;
			return;
		}

		List<BlockPos> blocks = findBlocks(player);

		if (breakInstantly(minecraft, player, blocks)) {
			current = null;
			return;
		}

		// Starting on another block would lose the progress on this one.
		if (current == null || !blocks.contains(current)) {
			current = blocks.isEmpty() ? null : blocks.getFirst();
		}

		if (current != null) {
			Direction side = sideOf(player, current);

			if (minecraft.gameMode.continueDestroyBlock(current, side)) {
				minecraft.level.addBreakingBlockEffect(current, side);
				player.swing(InteractionHand.MAIN_HAND);
			}
		}
	}

	/** Grass, flowers and everything in Creative. Those don't have to wait for each other. */
	private static boolean breakInstantly(Minecraft minecraft, LocalPlayer player, List<BlockPos> blocks) {
		// Working out how fast a block breaks is slow, and comes out the same for every block of one kind.
		Map<BlockState, Boolean> instantKinds = new HashMap<>();
		List<BlockPos> instant = new ArrayList<>();

		for (BlockPos pos : blocks) {
			if (instant.size() >= MAX_INSTANT_PER_TICK) {
				break;
			}

			if (player.hasInfiniteMaterials() || instantKinds.computeIfAbsent(player.level().getBlockState(pos),
					state -> state.getDestroyProgress(player, player.level(), pos) >= 1)) {
				instant.add(pos);
			}
		}

		instant.forEach(pos -> minecraft.gameMode.startDestroyBlock(pos, sideOf(player, pos)));

		if (!instant.isEmpty()) {
			player.swing(InteractionHand.MAIN_HAND);
		}

		return !instant.isEmpty();
	}

	private static Direction sideOf(LocalPlayer player, BlockPos pos) {
		return Direction.getApproximateNearest(player.getEyePosition().subtract(Vec3.atCenterOf(pos)));
	}


	private List<BlockPos> findBlocks(LocalPlayer player) {
		int reach = range.get().intValue();
		BlockPos center = player.blockPosition();
		int lowest = keepFloor.get() ? 0 : -reach;
		List<String> names = only.parts().stream().map(name -> name.toLowerCase(Locale.ROOT).replace(' ', '_')).toList();
		List<BlockPos> found = new ArrayList<>();
		// What isWithinBlockInteractionRange checks. That asks every module for the reach again for each block.
		Vec3 eye = player.getEyePosition();
		double interaction = player.blockInteractionRange();

		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-reach, lowest, -reach), center.offset(reach, reach, reach))) {
			if (new AABB(pos).distanceToSqr(eye) < interaction * interaction && isWanted(player, pos, names)) {
				found.add(pos.immutable());
			}
		}

		found.sort(Comparator.comparingDouble(pos -> pos.distToCenterSqr(eye)));
		return found;
	}

	private boolean isWanted(LocalPlayer player, BlockPos pos, List<String> names) {
		BlockState block = player.level().getBlockState(pos);

		if (block.isAir() || !block.getFluidState().isEmpty() && block.getShape(player.level(), pos).isEmpty()
				|| block.getDestroySpeed(player.level(), pos) < 0 || spareStorage.get() && block.hasBlockEntity()) {
			return false;
		}

		if (names.isEmpty()) {
			return true;
		}

		String name = BuiltInRegistries.BLOCK.getKey(block.getBlock()).getPath();
		return names.stream().anyMatch(name::contains);
	}

	@Override
	protected void onDeactivate() {
		current = null;
	}
}
