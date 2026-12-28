package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;

/** Presses the respawn button for you. In hardcore the choice stays yours. */
public final class AutoRespawnModule extends Module {
	private static final int TICKS_PER_SECOND = 20;
	/** How long to wait for the server before asking again. */
	private static final int RETRY_TICKS = 40;

	public final NumberSetting delay = add(new NumberSetting("delay", "Wait", 0.5, 0, 5, 0.5, " s"));

	private int deadTicks;

	public AutoRespawnModule() {
		super("auto_respawn", "Auto Respawn", "Skips the death screen", Category.PLAYER, Icon.RESPAWN);
	}

	/** Modules stop while the player is dead, which is exactly when this one has something to do. */
	@Override
	protected void onIdleTick(LocalPlayer player) {
		if (!isEnabled() || !(Minecraft.getInstance().screen instanceof DeathScreen)
				|| player.level().getLevelData().isHardcore()) {
			deadTicks = 0;
			return;
		}

		if (deadTicks++ >= delay.get() * TICKS_PER_SECOND) {
			player.respawn();
			deadTicks = -RETRY_TICKS;
		}
	}

	@Override
	protected void onWorldLeft() {
		deadTicks = 0;
	}
}
