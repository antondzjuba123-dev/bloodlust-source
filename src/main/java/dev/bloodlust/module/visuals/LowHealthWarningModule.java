package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** Reddens the edges of the screen and beats like a heart while your health is low. {@link dev.bloodlust.hud.LowHealthHud} draws it. */
public final class LowHealthWarningModule extends Module {
	private static final float HEALTH_PER_HEART = 2;
	private static final int SLOWEST_BEAT = 28;
	private static final int FASTEST_BEAT = 12;
	private static final float BEAT_VOLUME = 0.7F;

	public final NumberSetting threshold = add(new NumberSetting("threshold", "Warn below", 4, 1, 10, 0.5, " hearts"));
	public final BooleanSetting sound = add(new BooleanSetting("sound", "Heartbeat sound", true));
	public final BooleanSetting pulse = add(new BooleanSetting("pulse", "Pulse", true));

	private int ticks;

	public LowHealthWarningModule() {
		super("low_health_warning", "Low Health Warning", "Warns you when you are hurt", Category.VISUALS, Icon.HEART);
		alsoKnownAs("LowHealth", "HealthVignette", "DangerWarning");
	}

	/** How bad it is, from 0 when your health is fine to 1 when you are almost dead. */
	public float danger(LocalPlayer player) {
		float limit = threshold.get().floatValue() * HEALTH_PER_HEART;
		float health = player.getHealth() + player.getAbsorptionAmount();
		return isActive() && health < limit ? Math.clamp(1 - health / limit, 0.15F, 1) : 0;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		float danger = danger(player);

		if (danger <= 0 || !sound.get()) {
			ticks = 0;
			return;
		}

		// The worse it gets, the faster the beat.
		int gap = Math.round(SLOWEST_BEAT + (FASTEST_BEAT - SLOWEST_BEAT) * danger);

		if (ticks++ % gap == 0) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, 1, BEAT_VOLUME));
		}
	}

	@Override
	protected void onDeactivate() {
		ticks = 0;
	}

	@Override
	protected void onWorldLeft() {
		ticks = 0;
	}
}
