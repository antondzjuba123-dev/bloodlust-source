package dev.bloodlust.gui;

import dev.bloodlust.Bloodlust;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;

/** The sounds of the interface, as loud as the player wants them. */
public final class Sounds {
	/** Twice as loud as the game's own buttons. */
	private static final float LOUDEST = 0.5F;
	private static final float HIGHER = 1.25F;
	private static final float LOWER = 0.85F;

	private Sounds() {
	}

	public static void click() {
		if (Bloodlust.appearance().sounds.get()) {
			play(1);
		}
	}

	/** A key switched a module on or off. */
	public static void toggled(boolean on) {
		if (Bloodlust.appearance().toggleSound.get()) {
			play(on ? HIGHER : LOWER);
		}
	}

	private static void play(float pitch) {
		Appearance appearance = Bloodlust.appearance();
		float volume = LOUDEST * appearance.volume.get().floatValue() / 100;
		Minecraft.getInstance().getSoundManager().play(
				SimpleSoundInstance.forUI(appearance.clickSound.get().sound(), pitch, volume));
	}
}
