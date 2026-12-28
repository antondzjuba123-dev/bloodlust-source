package dev.bloodlust.gui;

import dev.bloodlust.setting.Labeled;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/** What a click in the menu sounds like. */
public enum ClickSound implements Labeled {
	CLICK("Click", () -> SoundEvents.UI_BUTTON_CLICK.value()),
	WOOD("Wood", () -> SoundEvents.WOODEN_BUTTON_CLICK_ON),
	POP("Pop", () -> SoundEvents.ITEM_PICKUP),
	BELL("Bell", () -> SoundEvents.NOTE_BLOCK_BELL.value()),
	CHIME("Chime", () -> SoundEvents.AMETHYST_BLOCK_CHIME);

	private final String label;
	/** Looked up late, because the settings exist before the game has its sounds. */
	private final Supplier<SoundEvent> sound;

	ClickSound(String label, Supplier<SoundEvent> sound) {
		this.label = label;
		this.sound = sound;
	}

	@Override
	public String label() {
		return label;
	}

	SoundEvent sound() {
		return sound.get();
	}
}
