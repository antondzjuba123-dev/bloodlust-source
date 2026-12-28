package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.visuals.CrosshairModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;

/** The player's own crosshair, with the attack charge below it. */
public final class CrosshairHud {
	private static final float OUTLINE = 0.5F;
	private static final int OUTLINE_COLOR = 0xB0000000;
	private static final float BAR_WIDTH = 16;
	private static final float BAR_TOP = 7;

	private final CrosshairModule options;

	CrosshairHud(CrosshairModule options) {
		this.options = options;
	}

	void render(Canvas canvas, Minecraft minecraft, LocalPlayer player) {
		if (!options.replacesCrosshair()) {
			return;
		}

		boolean onTarget = minecraft.crosshairPickEntity instanceof LivingEntity living && living.isAlive();
		int color = options.react.get() && onTarget ? Theme.DANGER : options.accent.get() ? Theme.highlight() : Theme.TEXT;
		canvas.begin(canvas.screenWidth() / 2, canvas.screenHeight() / 2);

		if (options.outline.get()) {
			drawShape(canvas, OUTLINE, OUTLINE_COLOR);
		}

		drawShape(canvas, 0, color);
		float charge = player.getAttackStrengthScale(0);

		if (options.charge.get() && charge < 1) {
			float top = options.gap.get().floatValue() + options.length.get().floatValue() + BAR_TOP;
			canvas.rect(-BAR_WIDTH / 2, top, BAR_WIDTH, 1.5F, OUTLINE_COLOR);
			canvas.rect(-BAR_WIDTH / 2, top, BAR_WIDTH * charge, 1.5F, color);
		}

		canvas.end();
	}

	/** @param grow how much bigger than the crosshair itself, for the outline */
	private void drawShape(Canvas canvas, float grow, int color) {
		float length = options.length.get().floatValue();
		float half = options.width.get().floatValue() / 2;
		float near = options.gap.get().floatValue() - grow;
		float far = length + 2 * grow;
		float thick = 2 * (half + grow);

		if (length > 0) {
			canvas.rect(-half - grow, -near - far, thick, far, color);
			canvas.rect(-half - grow, near, thick, far, color);
			canvas.rect(-near - far, -half - grow, far, thick, color);
			canvas.rect(near, -half - grow, far, thick, color);
		}

		if (options.dot.get()) {
			canvas.rect(-half - grow, -half - grow, thick, thick, color);
		}
	}
}
