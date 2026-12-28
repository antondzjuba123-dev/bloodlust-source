package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.combat.AutoTargetModule;
import dev.bloodlust.module.combat.TargetRules;
import java.util.Locale;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** Shows Auto Target's current target below the crosshair: name, distance and health. */
final class TargetHud {
	static final float WIDTH = 164;
	static final float HEIGHT = 36;
	/** As a share of the screen's height. */
	static final float TOP = 0.6F;
	private static final float PADDING = 7;
	private static final float TILE = 22;

	private final AutoTargetModule autoTarget;
	private final Smooth visibility = new Smooth(0, 14);
	private final Smooth health = new Smooth(1, 12);
	/** Kept for a moment after the target is gone, so the panel can fade out with its last contents. */
	private @Nullable LivingEntity shown;

	TargetHud(AutoTargetModule autoTarget) {
		this.autoTarget = autoTarget;
	}

	void render(Canvas canvas, LocalPlayer player, float seconds) {
		LivingEntity target = autoTarget.panel.get() ? autoTarget.target() : null;
		float alpha = visibility.update(target != null ? 1 : 0, seconds);

		if (target != null && target != shown) {
			shown = target;
			health.snap(healthFraction(target));
		}

		if (alpha <= 0.02F || shown == null) {
			shown = target;
			return;
		}

		canvas.begin((canvas.screenWidth() - WIDTH) / 2, canvas.screenHeight() * TOP + 6 * (1 - alpha));
		canvas.setAlpha(alpha);
		canvas.outlinedRoundRect(0, 0, WIDTH, HEIGHT, 6, Theme.HUD, Theme.HUD_OUTLINE);
		canvas.accentRoundRect(PADDING, PADDING, TILE, TILE, 5, 0, 0.5F);
		canvas.icon(Icon.CROSSHAIR, PADDING + TILE / 2, PADDING + TILE / 2, 12, Theme.onAccent());

		float left = PADDING + TILE + 8;
		float right = WIDTH - PADDING - 2;
		String distance = String.format(Locale.ROOT, "%.1f m", TargetRules.distance(player, shown));
		canvas.textRight(distance, right, 12, TextStyle.SMALL, Theme.TEXT_MUTED);
		float nameWidth = right - left - canvas.textWidth(distance, TextStyle.SMALL) - 6;
		canvas.text(canvas.fit(shown.getDisplayName().getString(), TextStyle.STRONG, nameWidth), left, 12,
				TextStyle.STRONG, Theme.TEXT);

		String points = Math.round(Math.ceil(shown.getHealth())) + "/" + Math.round(shown.getMaxHealth());
		float barWidth = right - left - canvas.textWidth(points, TextStyle.SMALL_STRONG) - 6;
		float filled = health.update(healthFraction(shown), seconds);
		canvas.roundRect(left, 22.5F, barWidth, 4, 2, Theme.CONTROL);
		canvas.roundRect(left, 22.5F, barWidth * filled, 4, 2, Theme.condition(filled));
		canvas.textRight(points, right, 24.5F, TextStyle.SMALL_STRONG, Theme.TEXT);
		canvas.setAlpha(1);
		canvas.end();
	}

	private static float healthFraction(LivingEntity entity) {
		return Math.clamp(entity.getHealth() / entity.getMaxHealth(), 0.0F, 1.0F);
	}
}
