package dev.bloodlust.gui.component;

import dev.bloodlust.config.WaypointStore;
import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.world.WaypointsModule;
import dev.bloodlust.waypoint.Waypoint;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** The page where waypoints are added, hidden and deleted. */
public final class WaypointList {
	private static final float FIELD_HEIGHT = 24;
	private static final float BUTTON_WIDTH = 84;
	private static final float ROW = 36;
	private static final float GAP = 6;
	private static final float TILE = 22;
	private static final int MAX_NAME_LENGTH = 32;

	private final WaypointStore store;
	private final WaypointsModule module;
	private final ScrollArea scroll = new ScrollArea();
	public final TextField name = new TextField("waypoint", Icon.MAP_PIN, "Name this place", MAX_NAME_LENGTH);

	public WaypointList(WaypointStore store, WaypointsModule module) {
		this.store = store;
		this.module = module;
	}

	public void draw(Ui ui, float x, float y, float width, float height) {
		name.draw(ui, x, y, width - BUTTON_WIDTH - 8, FIELD_HEIGHT);
		Buttons.accent(ui, "waypoint:add", Icon.PLUS, "Add here", x + width - BUTTON_WIDTH, y, BUTTON_WIDTH, FIELD_HEIGHT,
				this::addHere);

		List<Waypoint> waypoints = store.here();
		float top = y + FIELD_HEIGHT + 10;

		if (waypoints.isEmpty()) {
			float centerX = x + width / 2;
			ui.canvas.textCentered("No waypoints in this world yet", centerX, top + 44, TextStyle.STRONG, Theme.TEXT);
			ui.canvas.textCentered("Type a name and press Enter to save the place you are standing at", centerX, top + 60,
					TextStyle.SMALL, Theme.TEXT_MUTED);
			return;
		}

		float rowY = scroll.begin(ui, x, top, width, height - FIELD_HEIGHT - 10);

		for (int i = 0; i < waypoints.size(); i++) {
			drawRow(ui, waypoints.get(i), "waypoint:" + i, x, rowY + i * (ROW + GAP), width);
		}

		scroll.end(ui, waypoints.size() * (ROW + GAP));
	}

	private void drawRow(Ui ui, Waypoint waypoint, String id, float x, float y, float width) {
		Canvas canvas = ui.canvas;
		float centerY = y + ROW / 2;
		canvas.outlinedRoundRect(x, y, width, ROW, 9, Theme.CARD, Theme.OUTLINE);
		float before = canvas.multiplyAlpha(waypoint.visible() ? 1 : 0.45F);

		if (waypoint.death()) {
			canvas.roundRect(x + 7, centerY - TILE / 2, TILE, TILE, 7, Theme.DANGER);
		} else {
			canvas.accentRoundRect(x + 7, centerY - TILE / 2, TILE, TILE, 7, 0, 0.8F);
		}

		canvas.icon(waypoint.death() ? Icon.SKULL : Icon.MAP_PIN, x + 7 + TILE / 2, centerY, 12, Theme.TEXT_ON_ACCENT);
		float left = x + TILE + 15;
		float textWidth = width - TILE - 15 - 60;
		canvas.text(canvas.fit(waypoint.name(), TextStyle.STRONG, textWidth), left, centerY - 6, TextStyle.STRONG, Theme.TEXT);
		canvas.text(canvas.fit(describe(waypoint), TextStyle.SMALL, textWidth), left, centerY + 7, TextStyle.SMALL,
				Theme.TEXT_MUTED);
		canvas.setAlpha(before);

		Buttons.icon(ui, id + ":show", waypoint.visible() ? Icon.VISUALS : Icon.HIDDEN, x + width - 42, centerY,
				waypoint.visible() ? Theme.highlight() : Theme.TEXT_MUTED, waypoint.visible() ? "Hide this waypoint"
						: "Show this waypoint", () -> store.setVisible(waypoint, !waypoint.visible()));
		Buttons.icon(ui, id + ":delete", Icon.TRASH, x + width - 18, centerY, Theme.TEXT_MUTED, "Delete this waypoint",
				() -> store.remove(waypoint));
	}

	private static String describe(Waypoint waypoint) {
		String place = waypoint.pos().getX() + "  " + waypoint.pos().getY() + "  " + waypoint.pos().getZ() + "  \u00B7  "
				+ waypoint.dimensionName();
		LocalPlayer player = Minecraft.getInstance().player;

		return player != null && waypoint.isIn(player.level())
				? place + "  \u00B7  " + Math.round(WaypointsModule.distance(player, waypoint)) + " m away"
				: place;
	}

	/** Saves the place the player is standing at under the typed name. */
	public void addHere() {
		LocalPlayer player = Minecraft.getInstance().player;

		if (player != null) {
			module.addHere(player, name.isBlank() ? "Waypoint " + (store.here().size() + 1) : name.text().strip());
			name.set("");
			scroll.toTop();
		}
	}

	public void scroll(double notches) {
		scroll.scroll(notches);
	}
}
