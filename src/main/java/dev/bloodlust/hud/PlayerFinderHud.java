package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.world.FoundPlayer;
import dev.bloodlust.module.world.PlayerFinderModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

/** Who the closest player is and how far away, with an arrow that points at them. Sits below the info panel. */
final class PlayerFinderHud {
	private static final float MARGIN = 6;
	private static final float HEIGHT = 34;
	private static final float PADDING = 6;
	private static final float TILE = 22;
	private static final float FACE = 9;
	private static final float GAP = 8;
	private static final float MAX_NAME_WIDTH = 110;
	/** Standing a step higher or lower is not worth mentioning. */
	private static final double SAME_HEIGHT = 1.5;

	private final PlayerFinderModule finder;

	PlayerFinderHud(PlayerFinderModule finder) {
		this.finder = finder;
	}

	/**
	 * @param top where the info panel ends, in canvas units
	 * @return where this panel ends, or {@code top} if it is not there
	 */
	float render(Canvas canvas, LocalPlayer player, float top, float partialTick) {
		if (!finder.isActive()) {
			return top;
		}

		canvas.begin(MARGIN, top + MARGIN);
		FoundPlayer found = finder.closest();

		if (found == null) {
			drawPanel(canvas, "Nobody found", "", "No other players around");
			canvas.roundRect(PADDING, PADDING, TILE, TILE, 7, Theme.CONTROL);
			canvas.icon(Icon.FIND_PLAYER, PADDING + TILE / 2, PADDING + TILE / 2, 12, Theme.TEXT_MUTED);
		} else {
			String name = canvas.fit(found.name(), TextStyle.STRONG, MAX_NAME_WIDTH - FACE - 4);
			float left = drawPanel(canvas, name, describeDistance(found, player), describePlace(found, player));
			canvas.face(found.info().getSkin(), left, 12 - FACE / 2, FACE);

			double turn = found.turn(Minecraft.getInstance().gameRenderer.getMainCamera(), partialTick);
			canvas.accentRoundRect(PADDING, PADDING, TILE, TILE, 7, 0.1F, 0.9F);
			canvas.rotatedIcon(Icon.POINTER, PADDING + TILE / 2, PADDING + TILE / 2, 12, Theme.TEXT_ON_ACCENT,
					(float) Math.toRadians(turn));
		}

		canvas.end();
		return top + MARGIN + HEIGHT;
	}

	/** Draws everything but the tile, and leaves room for a face if there is a distance. Returns where the text starts. */
	private static float drawPanel(Canvas canvas, String title, String distance, String detail) {
		float left = PADDING + TILE + GAP;
		float titleLeft = distance.isEmpty() ? left : left + FACE + 4;
		float titleEnd = titleLeft + canvas.textWidth(title, TextStyle.STRONG);
		float distanceWidth = distance.isEmpty() ? 0 : 12 + canvas.textWidth(distance, TextStyle.SMALL_STRONG);
		float end = Math.max(titleEnd + distanceWidth, left + canvas.textWidth(detail, TextStyle.SMALL));

		canvas.outlinedRoundRect(0, 0, end + GAP, HEIGHT, 8, Theme.HUD, Theme.HUD_OUTLINE);
		canvas.text(title, titleLeft, 12, TextStyle.STRONG, Theme.TEXT);
		canvas.textRight(distance, end, 12, TextStyle.SMALL_STRONG, Theme.highlight());
		canvas.text(detail, left, 24, TextStyle.SMALL, Theme.TEXT_MUTED);
		return left;
	}

	private static String describeDistance(FoundPlayer found, LocalPlayer player) {
		double distance = found.distance(player);

		if (Double.isInfinite(distance)) {
			return "Far";
		}

		return (found.entity() == null ? "~" : "") + Math.round(distance) + " m";
	}

	private static String describePlace(FoundPlayer found, LocalPlayer player) {
		Entity entity = found.entity();

		if (entity == null) {
			return Double.isInfinite(found.distance(player)) ? "Follow the arrow" : "Out of view";
		}

		double higher = entity.getY() - player.getY();

		if (Math.abs(higher) < SAME_HEIGHT) {
			return "Same height as you";
		}

		return Math.round(Math.abs(higher)) + (higher > 0 ? " m above you" : " m below you");
	}
}
