package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.movement.FlyModule;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Makes the top of water solid for the player. Sneaking lets you sink in, and after a long fall you splash
 * through instead of hitting the surface like a floor.
 */
public final class JesusModule extends Module {
	private static final double MAX_FALL_ONTO_WATER = 3.0;
	/** Flowing water drops by 1/9 of a block at a time. This lets you walk up those steps. */
	private static final double STEP_UP = 0.12;
	private static final double EPSILON = 1.0E-4;
	private static final double RISE_ACCELERATION = 0.08;
	private static final double MAX_RISE_SPEED = 0.3;

	public final BooleanSetting floatUp = add(new BooleanSetting("float_up", "Rise to the surface", true));

	private final FlyModule fly;

	public JesusModule(FlyModule fly) {
		super("jesus", "Jesus", "Walk on water", Category.PLAYER, Icon.WAVES);
		this.fly = fly;
	}

	/** Adds a floor on top of water to the collision shape of the block at {@code pos}. */
	public VoxelShape addSurface(VoxelShape original, LocalPlayer player, BlockGetter level, BlockPos pos) {
		if (!isActive() || fly.isActive() || player.isShiftKeyDown() || player.fallDistance > MAX_FALL_ONTO_WATER) {
			return original;
		}

		double height = surfaceHeight(level, pos);

		if (height <= 0) {
			return original;
		}

		double reach = player.onGround() ? STEP_UP : EPSILON;

		if (player.getY() < pos.getY() + height - reach) {
			return original;
		}

		return Shapes.or(original, Shapes.box(0, 0, 0, 1, height, 1));
	}

	/** Height of the water surface inside this block, or 0 if there is no open surface here. */
	private static double surfaceHeight(BlockGetter level, BlockPos pos) {
		FluidState fluid = level.getFluidState(pos);

		if (!fluid.is(FluidTags.WATER) || level.getFluidState(pos.above()).is(FluidTags.WATER)) {
			return 0;
		}

		return fluid.getOwnHeight();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (!floatUp.get() || !player.isInWater() || player.isShiftKeyDown() || player.isPassenger() || fly.isActive()) {
			return;
		}

		Vec3 motion = player.getDeltaMovement();

		if (motion.y < MAX_RISE_SPEED) {
			player.setDeltaMovement(motion.x, Math.min(motion.y + RISE_ACCELERATION, MAX_RISE_SPEED), motion.z);
		}
	}
}
