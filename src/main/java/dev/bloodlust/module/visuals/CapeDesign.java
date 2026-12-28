package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.setting.Labeled;
import java.util.Locale;
import net.minecraft.core.ClientAsset;

/** The capes in assets/bloodlust/textures/cape. tools/build_capes.ps1 draws them. */
public enum CapeDesign implements Labeled {
	DUSK("Dusk"),
	EMBER("Ember"),
	AURORA("Aurora"),
	MIDNIGHT("Midnight");

	final ClientAsset.Texture texture;
	private final String label;

	CapeDesign(String label) {
		this.label = label;
		this.texture = new ClientAsset.ResourceTexture(Bloodlust.id("cape/" + name().toLowerCase(Locale.ROOT)));
	}

	@Override
	public String label() {
		return label;
	}
}
