package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Jumps at the last moment before you would walk off an edge. Sneaking keeps you on the ground as usual. */
public final class ParkourModule extends Module {
	/** A step down of one block is not an edge. */
	private static final double DEEPEST_STEP = 1.1;
	private static final double SLOWEST = 0.02;

	public final BooleanSetting sprintOnly = add(new BooleanSetting("sprint_only", "Only while sprinting", false));

	private final FlyModule fly;
	/** How far the player moved in the last tick, which is about as far as they will move in the next one. */
	private Vec3 step = Vec3.ZERO;

	public ParkourModule(FlyModule fly) {
		super("parkour", "Parkour", "Jumps at edges for you", Category.MOVEMENT, Icon.LEAP);
		alsoKnownAs("EdgeJump", "AutoParkour");
		this.fly = fly;
	}

	/** Adds the jump key when the ground is about to end. */
	public Input apply(Input keys) {
		LocalPlayer player = Minecraft.getInstance().player;

		if (!isActive() || player == null || fly.isActive() || !MoveKeys.isOnFoot(player) || !MoveKeys.isMoving(keys)
				|| keys.shift() || sprintOnly.get() && !player.isSprinting() || !isAtEdge(player)) {
			return keys;
		}

		return MoveKeys.withJump(keys);
	}

	private boolean isAtEdge(LocalPlayer player) {
		AABB next = player.getBoundingBox().move(step).expandTowards(0, -DEEPEST_STEP, 0);
		return step.horizontalDistance() > SLOWEST && player.level().noCollision(player, next);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		step = new Vec3(player.getX() - player.xo, 0, player.getZ() - player.zo);
	}

	@Override
	protected void onDeactivate() {
		step = Vec3.ZERO;
	}
}
