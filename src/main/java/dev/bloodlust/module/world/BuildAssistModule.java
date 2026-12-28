package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;

/** Carries on with a row after you place its first block. Sneaking places a single one. */
public final class BuildAssistModule extends Module {
	private static final float LINE_WIDTH = 2;

	public final NumberSetting length = add(new NumberSetting("length", "Row length", 5, 2, 16, 1, " blocks"));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private final Deque<BlockPos> row = new ArrayDeque<>();
	private Item item = Items.AIR;

	public BuildAssistModule() {
		super("build_assist", "Build Assist", "Place whole rows at once", Category.WORLD, Icon.WAND);
	}

	/** Where a block goes when you click here. Grass and water make room for it. */
	public static BlockPos spotFor(LocalPlayer player, BlockHitResult hit) {
		BlockPos clicked = hit.getBlockPos();
		return BlockPlacer.isOpen(player.level(), clicked) ? clicked : clicked.relative(hit.getDirection());
	}

	/** Called after the player used an item on a block. The row goes away from the side that was clicked. */
	public void onPlaced(LocalPlayer player, BlockPos spot, Direction away, Item used) {
		if (!isActive() || player.isShiftKeyDown() || !(used instanceof BlockItem block)
				|| !player.level().getBlockState(spot).is(block.getBlock())) {
			return;
		}

		row.clear();
		item = used;

		for (int i = 1; i < length.get(); i++) {
			row.add(spot.relative(away, i).immutable());
		}
	}

	@Override
	protected void onTick(LocalPlayer player) {
		BlockPos next = row.peek();

		if (next == null || player.isUsingItem()) {
			return;
		}

		int slot = BlockPlacer.find(player, stack -> stack.is(item));
		boolean placed = player.isWithinBlockInteractionRange(next, 0) && BlockPlacer.isOpen(player.level(), next)
				&& BlockPlacer.place(player, next, hotbar, slot);

		if (placed) {
			row.poll();
		} else {
			row.clear();
		}
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		GizmoStyle style = GizmoStyle.stroke(Theme.highlight(), LINE_WIDTH);
		row.forEach(pos -> Gizmos.cuboid(pos, style));
	}

	@Override
	protected void onDeactivate() {
		row.clear();
		hotbar.forget();
	}
}
