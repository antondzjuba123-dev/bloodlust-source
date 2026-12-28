package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.setting.Labeled;
import java.util.Locale;
import net.minecraft.resources.Identifier;

/** The looks in assets/bloodlust/post_effect. */
public enum ScreenLook implements Labeled {
	VIVID("Vivid"),
	WARM("Warm"),
	COLD("Cold"),
	SEPIA("Sepia"),
	GREY("Black and white"),
	SOFT("Soft"),
	PIXELS("Pixels"),
	INVERT("Inverted");

	final Identifier effect;
	private final String label;

	ScreenLook(String label) {
		this.label = label;
		this.effect = Bloodlust.id(name().toLowerCase(Locale.ROOT));
	}

	@Override
	public String label() {
		return label;
	}
}
