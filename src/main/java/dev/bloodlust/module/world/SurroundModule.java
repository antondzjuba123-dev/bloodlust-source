package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/** Puts obsidian or something just as tough on all four sides of your feet, and repairs it. */
public final class SurroundModule extends Module {
	/** Standing on a slab or a path counts as standing in the block above. */
	private static final double FEET = 0.5;

	public final BooleanSetting anyBlock = add(new BooleanSetting("any_block", "Use any full block", false));
	public final BooleanSetting stop = add(new BooleanSetting("stop", "Switch off when you jump", true));

	private final HotbarSwitch hotbar = new HotbarSwitch();

	public SurroundModule() {
		super("surround", "Surround", "Walls in your feet", Category.WORLD, Icon.WALL);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (stop.get() && player.input.keyPresses.jump()) {
			setEnabled(false);
			return;
		}

		if (Minecraft.getInstance().screen != null || !player.onGround() || player.isUsingItem()) {
			return;
		}

		BlockPos feet = BlockPos.containing(player.getX(), player.getY() + FEET, player.getZ());

		for (Direction side : Direction.Plane.HORIZONTAL) {
			BlockPos pos = feet.relative(side);

			if (BlockPlacer.isOpen(player.level(), pos) && !place(player, pos)
					&& BlockPlacer.isOpen(player.level(), pos.below()) && place(player, pos.below())) {
				place(player, pos);
			}
		}
	}

	private boolean place(LocalPlayer player, BlockPos pos) {
		return BlockPlacer.place(player, pos, hotbar, BlockPlacer.find(player, stack -> isTough(player, stack)));
	}

	private boolean isTough(LocalPlayer player, ItemStack stack) {
		return BlockPlacer.isFullBlock(player, stack) && (anyBlock.get()
				|| stack.getItem() instanceof BlockItem item && BlockPlacer.isBlastProof(item.getBlock()));
	}

	@Override
	protected void onDeactivate() {
		hotbar.forget();
	}
}
