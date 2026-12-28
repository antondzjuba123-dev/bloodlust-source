package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.visuals.LowHealthWarningModule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/** A red glow around the edges of the screen that beats like a heart. It is not a panel, so it can't be moved. */
final class LowHealthHud {
	/** How many bands the glow is made of. */
	private static final int BANDS = 24;
	/** The glow reaches this far into the screen, as a share of its smaller side. */
	private static final float REACH = 0.22F;
	private static final float STRONGEST = 0.55F;
	private static final int RED = 0xFFE01830;
	private static final float BEATS_PER_SECOND_CALM = 1.1F;
	private static final float BEATS_PER_SECOND_SCARED = 2.2F;

	private final LowHealthWarningModule options;

	LowHealthHud(LowHealthWarningModule options) {
		this.options = options;
	}

	void render(Canvas canvas, LocalPlayer player) {
		float danger = options.danger(player);

		if (danger <= 0) {
			return;
		}

		float strength = danger * STRONGEST;

		if (options.pulse.get()) {
			float rate = Mth.lerp(danger, BEATS_PER_SECOND_CALM, BEATS_PER_SECOND_SCARED);
			float beat = (float) Math.sin(Util.getMillis() / 1000.0 * rate * 2 * Math.PI) * 0.5F + 0.5F;
			strength *= 0.55F + 0.45F * beat;
		}

		float width = canvas.screenWidth();
		float height = canvas.screenHeight();
		float depth = Math.min(width, height) * REACH;
		float band = depth / BANDS;
		canvas.begin(0, 0);

		for (int i = 0; i < BANDS; i++) {
			float left = 1 - (float) i / BANDS;
			int color = Theme.fade(RED, strength * left * left);
			float inset = i * band;
			canvas.rect(inset, inset, width - 2 * inset, band, color);
			canvas.rect(inset, height - inset - band, width - 2 * inset, band, color);
			canvas.rect(inset, inset + band, band, height - 2 * inset - 2 * band, color);
			canvas.rect(width - inset - band, inset + band, band, height - 2 * inset - 2 * band, color);
		}

		canvas.end();
	}
}
