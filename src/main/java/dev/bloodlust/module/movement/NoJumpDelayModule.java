package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.mixin.LivingEntityAccessor;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import net.minecraft.client.player.LocalPlayer;

/** Removes the short wait between jumps, so holding the jump key hops again the moment you land. */
public final class NoJumpDelayModule extends Module {
	public NoJumpDelayModule() {
		super("no_jump_delay", "No Jump Delay", "No wait between jumps", Category.MOVEMENT, Icon.HOURGLASS);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		((LivingEntityAccessor) player).bloodlust$setNoJumpDelay(0);
	}
}
