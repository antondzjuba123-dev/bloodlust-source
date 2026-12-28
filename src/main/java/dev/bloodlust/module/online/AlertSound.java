package dev.bloodlust.module.online;

import dev.bloodlust.setting.Labeled;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.jspecify.annotations.Nullable;

/** The sounds that modules make to get your attention. */
public enum AlertSound implements Labeled {
	OFF("Off", null),
	PING("Ping", () -> SoundEvents.NOTE_BLOCK_PLING.value()),
	BELL("Bell", () -> SoundEvents.NOTE_BLOCK_BELL.value()),
	CHIME("Chime", () -> SoundEvents.AMETHYST_BLOCK_CHIME),
	POP("Pop", () -> SoundEvents.EXPERIENCE_ORB_PICKUP);

	private static final float VOLUME = 0.8F;

	private final String label;
	/** Looked up late, because the settings exist before the game has its sounds. */
	private final @Nullable Supplier<SoundEvent> sound;

	AlertSound(String label, @Nullable Supplier<SoundEvent> sound) {
		this.label = label;
		this.sound = sound;
	}

	@Override
	public String label() {
		return label;
	}

	public void play() {
		play(1);
	}

	/** Lower pitches sound like "less good news". */
	public void play(float pitch) {
		if (sound != null) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound.get(), pitch, VOLUME));
		}
	}
}
