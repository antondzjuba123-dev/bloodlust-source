package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Climbs ladders, vines and scaffolding faster than the game does. Sneaking holds on as usual. */
public final class FastLadderModule extends Module {
	private static final double TICKS_PER_SECOND = 20;

	public final NumberSetting speed = add(new NumberSetting("speed", "Climb speed", 6, 3, 16, 0.5, " blocks/s"));

	public FastLadderModule() {
		super("fast_ladder", "Fast Ladder", "Climb ladders faster", Category.MOVEMENT, Icon.LADDER);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (!player.onClimbable() || player.isShiftKeyDown() || player.getAbilities().flying
				|| !player.horizontalCollision && !player.input.keyPresses.jump()) {
			return;
		}

		Vec3 motion = player.getDeltaMovement();
		player.setDeltaMovement(motion.x, Math.max(motion.y, speed.get() / TICKS_PER_SECOND), motion.z);
	}
}
