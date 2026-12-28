package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;

/** Lets you jump again in mid-air. Every press of the jump key is one jump. */
public final class AirJumpModule extends Module {
	/** In the first tick off the ground, the key press that shows up is still the one of the normal jump. */
	private static final int EARLIEST_TICK = 2;

	public final BooleanSetting unlimited = add(new BooleanSetting("unlimited", "No limit", false));
	public final NumberSetting jumps = add(new NumberSetting("jumps", "Jumps in the air", 1, 1, 10, 1, ""));

	private final FlyModule fly;
	private boolean held;
	private int airTicks;
	private int used;

	public AirJumpModule(FlyModule fly) {
		super("air_jump", "Air Jump", "Jump again in mid-air", Category.MOVEMENT, Icon.AIR_JUMP);
		this.fly = fly;
		jumps.showWhen(() -> !unlimited.get());
	}

	@Override
	protected void onTick(LocalPlayer player) {
		boolean pressed = player.input.keyPresses.jump() && !held;
		held = player.input.keyPresses.jump();

		if (player.onGround() || player.onClimbable() || player.isInWater() || player.isInLava()) {
			airTicks = 0;
			used = 0;
			return;
		}

		airTicks++;

		if (pressed && airTicks >= EARLIEST_TICK && (unlimited.get() || used < jumps.get()) && !fly.isActive()
				&& !player.getAbilities().flying && !player.isFallFlying() && !player.isPassenger()) {
			used++;
			player.jumpFromGround();
			player.resetFallDistance();
		}
	}

	@Override
	protected void onDeactivate() {
		held = false;
		airTicks = 0;
		used = 0;
	}
}
