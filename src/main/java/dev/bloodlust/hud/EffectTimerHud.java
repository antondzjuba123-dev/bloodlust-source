package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.visuals.EffectTimersModule;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;

/** Time left and level, written on the effect icons that the game draws in the top right corner. */
final class EffectTimerHud {
	// Where the game puts its icons, in GUI pixels. Helpful effects are in the first row, harmful ones in the second.
	private static final float ICON = 24;
	private static final float ICON_STEP = 25;
	private static final float FIRST_ROW = 1;
	private static final float SECOND_ROW = 27;

	private static final int TICKS_PER_SECOND = 20;
	private static final int SECONDS_PER_HOUR = 3600;
	/** The game starts to blink the icon at this point. */
	private static final int ENDING_TICKS = 200;
	private static final float LABEL_HEIGHT = 9;

	private final EffectTimersModule options;

	EffectTimerHud(EffectTimersModule options) {
		this.options = options;
	}

	void render(Canvas canvas, Minecraft minecraft, LocalPlayer player) {
		if (!options.isActive() || minecraft.screen != null && minecraft.screen.showsActiveEffects()) {
			return;
		}

		List<MobEffectInstance> effects = player.getActiveEffects().stream().filter(MobEffectInstance::showIcon)
				.sorted(Comparator.reverseOrder()).toList();
		int helpful = 0;
		int harmful = 0;
		canvas.begin(0, 0);

		for (MobEffectInstance effect : effects) {
			boolean beneficial = effect.getEffect().value().isBeneficial();
			int column = beneficial ? ++helpful : ++harmful;
			float left = canvas.screenWidth() - canvas.fromGuiPixels(ICON_STEP * column);
			float top = canvas.fromGuiPixels(beneficial ? FIRST_ROW : SECOND_ROW);
			draw(canvas, effect, left, top, canvas.fromGuiPixels(ICON));
		}

		canvas.end();
	}

	private void draw(Canvas canvas, MobEffectInstance effect, float left, float top, float size) {
		if (!effect.isInfiniteDuration()) {
			int color = effect.endsWithin(ENDING_TICKS) ? Theme.DANGER : Theme.TEXT;
			label(canvas, describe(effect.getDuration()), left + size / 2, top + size - LABEL_HEIGHT / 2, color);
		}

		if (options.level.get() && effect.getAmplifier() > 0) {
			String level = Integer.toString(effect.getAmplifier() + 1);
			label(canvas, level, left + size - 4, top + LABEL_HEIGHT / 2, Theme.highlight());
		}
	}

	private static void label(Canvas canvas, String text, float centerX, float centerY, int color) {
		float width = canvas.textWidth(text, TextStyle.SMALL_STRONG) + 4;
		canvas.roundRect(centerX - width / 2, centerY - LABEL_HEIGHT / 2, width, LABEL_HEIGHT, 3, Theme.HUD);
		canvas.textCentered(text, centerX, centerY, TextStyle.SMALL_STRONG, color);
	}

	private static String describe(int ticks) {
		int seconds = ticks / TICKS_PER_SECOND;
		return seconds >= SECONDS_PER_HOUR ? seconds / SECONDS_PER_HOUR + "h"
				: String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
	}
}
