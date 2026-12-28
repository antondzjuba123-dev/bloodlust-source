package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Jumps up one-block steps for you while you walk into them. Anything taller or lower is left alone. */
public final class AutoJumpModule extends Module {
	/** How far ahead of the player to look for a step. */
	private static final double LOOK_AHEAD = 0.25;
	private static final double STEP_HEIGHT = 1.0;
	/** Stops floating point errors from counting a block you only touch as one that is in the way. */
	private static final double MARGIN = 0.01;

	public final BooleanSetting sprintOnly = add(new BooleanSetting("sprint_only", "Only while sprinting", false));
	public final BooleanSetting notSneaking = add(new BooleanSetting("not_sneaking", "Not while sneaking", true));

	private final FlyModule fly;

	public AutoJumpModule(FlyModule fly) {
		super("auto_jump", "Auto Jump", "Jumps up steps for you", Category.MOVEMENT, Icon.CHEVRONS_UP);
		this.fly = fly;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Input keys = player.input.keyPresses;

		if (!MoveKeys.isOnFoot(player) || fly.isActive() || player.onClimbable() || !MoveKeys.isMoving(keys)
				|| sprintOnly.get() && !player.isSprinting() || notSneaking.get() && (keys.shift() || player.isShiftKeyDown())) {
			return;
		}

		if (isOneBlockStep(player, MoveKeys.heading(player, keys).scale(LOOK_AHEAD))) {
			player.jumpFromGround();
		}
	}

	/** A wall that the normal walking up of the game can't manage, with room to land on top of it. */
	private static boolean isOneBlockStep(LocalPlayer player, Vec3 ahead) {
		Level level = player.level();
		AABB box = player.getBoundingBox().move(ahead);

		if (level.noCollision(player, box)
				|| level.noCollision(player, box.move(0, player.maxUpStep() + MARGIN, 0))) {
			return false;
		}

		return level.noCollision(player, player.getBoundingBox().move(0, STEP_HEIGHT, 0))
				&& level.noCollision(player, box.move(0, STEP_HEIGHT, 0));
	}
}
