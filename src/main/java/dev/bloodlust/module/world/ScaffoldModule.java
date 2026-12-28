package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.movement.FlyModule;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** Puts blocks from the hotbar under your feet, so you can walk over gaps and jump straight up into a tower. */
public final class ScaffoldModule extends Module {
	private static final int MAX_BLOCKS_PER_TICK = 4;
	/** Builds this many ticks of movement ahead, which is enough to never outrun the blocks. */
	private static final double TICKS_AHEAD = 2;

	public final NumberSetting ahead = add(new NumberSetting("ahead", "Build ahead", 0, 0, 4, 1, " blocks"));

	private final FlyModule fly;
	private final HotbarSwitch hotbar = new HotbarSwitch();

	public ScaffoldModule(FlyModule fly) {
		super("scaffold", "Scaffold", "Builds under your feet", Category.WORLD, Icon.BLOCKS);
		alsoKnownAs("Tower", "AutoBridge");
		this.fly = fly;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (Minecraft.getInstance().gameMode == null || fly.isActive() || player.getAbilities().flying
				|| player.isPassenger() || player.isUsingItem() || player.isInWater()) {
			return;
		}

		Vec3 motion = player.getDeltaMovement().multiply(1, 0, 1);
		double distance = Math.max(motion.length() * TICKS_AHEAD, motion.length() > 0.05 ? ahead.get() : 0);
		Vec3 direction = motion.normalize();
		int placed = 0;

		for (double step = 0; step <= distance && placed < MAX_BLOCKS_PER_TICK; step += 0.5) {
			BlockPos pos = BlockPos.containing(player.position().add(direction.scale(step))).below();

			if (BlockPlacer.isOpen(player.level(), pos) && !reach(player, pos)) {
				break;
			}

			placed++;
		}
	}

	/** Places a block here. Walking diagonally needs one to the side first, for this one to hold on to. */
	private boolean reach(LocalPlayer player, BlockPos pos) {
		if (place(player, pos)) {
			return true;
		}

		for (Direction side : Direction.Plane.HORIZONTAL) {
			BlockPos helper = pos.relative(side);

			if (BlockPlacer.isOpen(player.level(), helper) && place(player, helper)) {
				return place(player, pos);
			}
		}

		return false;
	}

	private boolean place(LocalPlayer player, BlockPos pos) {
		return BlockPlacer.place(player, pos, hotbar, BlockPlacer.findFullBlock(player));
	}

	@Override
	protected void onDeactivate() {
		hotbar.forget();
	}
}
