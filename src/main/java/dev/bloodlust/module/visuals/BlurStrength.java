package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.setting.Labeled;
import java.util.Locale;
import net.minecraft.resources.Identifier;

public enum BlurStrength implements Labeled {
	LIGHT("Light"),
	MEDIUM("Medium"),
	STRONG("Strong");

	final Identifier effect;
	private final String label;

	BlurStrength(String label) {
		this.label = label;
		this.effect = Bloodlust.id("motion_blur_" + name().toLowerCase(Locale.ROOT));
	}

	@Override
	public String label() {
		return label;
	}
}
