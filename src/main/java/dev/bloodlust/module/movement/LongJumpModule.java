package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Gives every jump a push in the direction you are moving. Sneaking keeps the normal jump. */
public final class LongJumpModule extends Module {
	/** Slower than any jump, but faster than stepping up something. */
	private static final double SLOWEST_JUMP = 0.2;

	public final NumberSetting boost = add(new NumberSetting("boost", "Push", 2, 1.2, 5, 0.2, "x"));

	private final FlyModule fly;
	private boolean wasOnGround;

	public LongJumpModule(FlyModule fly) {
		super("long_jump", "Long Jump", "Jump a lot further", Category.MOVEMENT, Icon.LONG_JUMP);
		this.fly = fly;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Vec3 motion = player.getDeltaMovement();
		boolean jumped = wasOnGround && !player.onGround() && motion.y > SLOWEST_JUMP;
		wasOnGround = player.onGround();

		if (jumped && MoveKeys.isMoving(player.input.keyPresses) && !player.isShiftKeyDown() && !fly.isActive()
				&& !player.getAbilities().flying) {
			player.setDeltaMovement(motion.multiply(boost.get(), 1, boost.get()));
		}
	}

	@Override
	protected void onDeactivate() {
		wasOnGround = false;
	}
}
