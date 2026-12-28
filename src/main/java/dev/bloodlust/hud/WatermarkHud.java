package dev.bloodlust.hud;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.visuals.WatermarkModule;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

/** The client's name with a few facts next to it, above everything else in the top left corner. */
public final class WatermarkHud {
	private static final float MARGIN = 6;
	private static final float HEIGHT = 22;
	private static final float LOGO = 20;
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

	private final WatermarkModule options;

	WatermarkHud(WatermarkModule options) {
		this.options = options;
	}

	/** Returns where it ends, or 0 if it is not there. */
	float render(Canvas canvas, Minecraft minecraft) {
		if (!options.isActive()) {
			return 0;
		}

		List<String> parts = new ArrayList<>();

		if (options.version.get()) {
			parts.add(Bloodlust.version());
		}

		if (options.fps.get()) {
			parts.add(minecraft.getFps() + " FPS");
		}

		if (options.clock.get()) {
			parts.add(LocalTime.now().format(TIME));
		}

		String name = options.text.isBlank() ? options.text.placeholder() : options.text.get().strip();
		String details = String.join("  \u00B7  ", parts);
		float left = 3 + LOGO + 4;
		float nameWidth = canvas.textWidth(name, TextStyle.STRONG);
		float detailsWidth = details.isEmpty() ? 0 : 7 + canvas.textWidth(details, TextStyle.SMALL);
		float center = HEIGHT / 2;

		float width = left + nameWidth + detailsWidth + 9;
		canvas.begin(MARGIN, MARGIN);
		canvas.shadow(0, 2, width, HEIGHT, 8, Theme.fade(Theme.SHADOW, 0.6F));
		canvas.outlinedRoundRect(0, 0, width, HEIGHT, 5, Theme.HUD, Theme.HUD_OUTLINE);
		canvas.logo(3, (HEIGHT - LOGO) / 2, LOGO, 0xFFFFFFFF);
		canvas.text(name, left, center, TextStyle.STRONG, Theme.TEXT);
		canvas.text(details, left + nameWidth + 7, center, TextStyle.SMALL, Theme.TEXT_MUTED);
		canvas.end();
		return MARGIN + HEIGHT;
	}
}
