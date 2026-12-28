package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;

/**
 * Speeds an elytra up without fireworks: the forward key pushes you where you look, the back key slows you down. Without
 * either, you glide as usual.
 */
public final class ElytraBoostModule extends Module {
	private static final double TICKS_PER_SECOND = 20;
	/** Share of the remaining difference to close every tick. Also decides how well it holds its height. */
	private static final double RESPONSE = 0.2;

	public final NumberSetting speed = add(new NumberSetting("speed", "Speed", 30, 10, 60, 5, " blocks/s"));

	public ElytraBoostModule() {
		super("elytra_boost", "Elytra Boost", "Glide without rockets", Category.MOVEMENT, Icon.ROCKET);
		alsoKnownAs("ElytraFly");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Input keys = player.input.keyPresses;

		if (!player.isFallFlying() || keys.forward() == keys.backward()) {
			return;
		}

		Vec3 goal = keys.forward() ? player.getLookAngle().scale(speed.get() / TICKS_PER_SECOND) : Vec3.ZERO;
		player.setDeltaMovement(player.getDeltaMovement().lerp(goal, RESPONSE));
	}
}
