package dev.bloodlust.gui;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** What Bloodlust puts on Minecraft's title screen: a darker panorama, and its name and version in the top left corner. */
public final class TitleArt {
	/** Neutral, so that the panorama keeps its own colours. */
	private static final int SHADE = 0x66000000;
	private static final float MARGIN = 10;
	private static final float ICON = 24;

	private TitleArt() {
	}

	/** Drawn over the panorama and under the buttons. */
	public static void shade(GuiGraphics graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		graphics.fill(0, 0, minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight(), SHADE);
	}

	/** The icon with the name and version next to it. Drawn instead of the Minecraft logo. */
	public static void corner(GuiGraphics graphics, float alpha) {
		Canvas canvas = new Canvas(Minecraft.getInstance(), graphics);
		float centerY = MARGIN + ICON / 2;
		float nameX = MARGIN + ICON + 6;

		canvas.begin(0, 0);
		canvas.setAlpha(alpha);
		canvas.logo(MARGIN, MARGIN, ICON, 0xFFFFFFFF);
		canvas.text("Bloodlust", nameX, centerY, TextStyle.TITLE, Theme.TEXT);
		canvas.text(Bloodlust.version(), nameX + canvas.textWidth("Bloodlust", TextStyle.TITLE) + 6, centerY + 1.5F,
				TextStyle.SMALL, Theme.TEXT_MUTED);
		canvas.end();
	}
}
