package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.visuals.MobFilter;
import dev.bloodlust.module.visuals.RadarModule;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** A round map of the mobs around you. Up is where you look. Sits below the other panels in the top left corner. */
final class RadarHud {
	private static final float MARGIN = 6;
	private static final float RADIUS = 38;
	/** Keeps the dots off the edge. */
	private static final float REACH = RADIUS - 5;
	private static final float DOT = 1.8F;
	private static final float NORTH = RADIUS - 7;
	/** Mobs this far above or below you are probably in another cave, so their dots are fainter. */
	private static final double OTHER_LEVEL = 8;
	private static final float FAINT = 0.4F;

	private final RadarModule radar;

	RadarHud(RadarModule radar) {
		this.radar = radar;
	}

	/**
	 * @param top where the panels above end, in canvas units
	 * @return where the map ends, or {@code top} if it is not there
	 */
	float render(Canvas canvas, LocalPlayer player, float top, float partialTick) {
		if (!radar.isActive() || !(player.level() instanceof ClientLevel level)) {
			return top;
		}

		double yaw = Math.toRadians(player.getViewYRot(partialTick));
		canvas.begin(MARGIN + RADIUS, top + MARGIN + RADIUS);
		canvas.outlinedRoundRect(-RADIUS, -RADIUS, 2 * RADIUS, 2 * RADIUS, RADIUS, Theme.HUD, Theme.HUD_OUTLINE);
		canvas.rect(-REACH, -0.25F, 2 * REACH, 0.5F, Theme.HUD_OUTLINE);
		canvas.rect(-0.25F, -REACH, 0.5F, 2 * REACH, Theme.HUD_OUTLINE);

		for (Entity entity : level.entitiesForRendering()) {
			int color = radar.colorOf(player, entity);

			if (color != MobFilter.NONE) {
				drawDot(canvas, entity.getPosition(partialTick).subtract(player.getPosition(partialTick)), yaw, color);
			}
		}

		canvas.textCentered("N", (float) Math.sin(yaw) * NORTH, (float) Math.cos(yaw) * NORTH, TextStyle.SMALL_STRONG,
				Theme.TEXT_MUTED);
		canvas.icon(Icon.POINTER, 0, 0, 10, Theme.highlight());
		canvas.end();
		return top + MARGIN + 2 * RADIUS;
	}

	private void drawDot(Canvas canvas, Vec3 offset, double yaw, int color) {
		double right = -offset.x * Math.cos(yaw) - offset.z * Math.sin(yaw);
		double ahead = -offset.x * Math.sin(yaw) + offset.z * Math.cos(yaw);
		double scale = REACH / radar.filter.range.get();
		float alpha = Math.abs(offset.y) > OTHER_LEVEL ? FAINT : 1;
		canvas.circle((float) (right * scale), (float) (-ahead * scale), DOT, Theme.fade(color, alpha));
	}
}
