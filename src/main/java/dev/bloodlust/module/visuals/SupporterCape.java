package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.setting.Labeled;
import java.util.Locale;
import net.minecraft.core.ClientAsset;

/** The capes for supporters. tools/build_capes.ps1 draws them, like the free ones in {@link CapeDesign}. */
public enum SupporterCape implements Labeled {
	BEST("Best you have"),
	BLOODLUST("Bloodlust"),
	GOLD("Gold"),
	NOTHING("Nothing");

	private final String label;

	SupporterCape(String label) {
		this.label = label;
	}

	ClientAsset.Texture texture() {
		return new ClientAsset.ResourceTexture(Bloodlust.id("cape/" + name().toLowerCase(Locale.ROOT)));
	}

	@Override
	public String label() {
		return label;
	}
}
