package dev.bloodlust.gui.component;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.ProfileStore;
import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import java.util.List;
import net.minecraft.client.Minecraft;

/** The page where the whole configuration is saved under a name, loaded again and passed on to others. */
public final class ProfileList {
	private static final float FIELD_HEIGHT = 24;
	private static final float BUTTON_WIDTH = 76;
	private static final float ROW = 36;
	private static final float GAP = 6;
	private static final float TILE = 22;
	private static final float ICON_GAP = 24;

	private final ProfileStore store;
	private final ScrollArea scroll = new ScrollArea();
	public final TextField name =
			new TextField("profile", Icon.FOLDER, "Name this profile", ProfileStore.MAX_NAME_LENGTH);

	public ProfileList(ProfileStore store) {
		this.store = store;
	}

	public void draw(Ui ui, float x, float y, float width, float height) {
		float buttons = 2 * BUTTON_WIDTH + 12;
		name.draw(ui, x, y, width - buttons, FIELD_HEIGHT);
		Buttons.accent(ui, "profile:save", Icon.SAVE, "Save", x + width - 2 * BUTTON_WIDTH - 6, y, BUTTON_WIDTH, FIELD_HEIGHT,
				this::saveTyped);
		Buttons.accent(ui, "profile:import", Icon.IMPORT, "Paste", x + width - BUTTON_WIDTH, y, BUTTON_WIDTH, FIELD_HEIGHT,
				this::paste);

		List<String> profiles = store.names();
		float top = y + FIELD_HEIGHT + 10;

		if (profiles.isEmpty()) {
			float centerX = x + width / 2;
			ui.canvas.textCentered("No profiles yet", centerX, top + 44, TextStyle.STRONG, Theme.TEXT);
			ui.canvas.textCentered("Type a name and press Enter to save everything the way it is now", centerX, top + 60,
					TextStyle.SMALL, Theme.TEXT_MUTED);
			return;
		}

		float rowY = scroll.begin(ui, x, top, width, height - FIELD_HEIGHT - 10);

		for (int i = 0; i < profiles.size(); i++) {
			drawRow(ui, profiles.get(i), "profile:" + i, x, rowY + i * (ROW + GAP), width);
		}

		scroll.end(ui, profiles.size() * (ROW + GAP));
	}

	private void drawRow(Ui ui, String profile, String id, float x, float y, float width) {
		Canvas canvas = ui.canvas;
		float centerY = y + ROW / 2;
		String account = account();
		boolean mine = profile.equals(store.profileOf(account));
		boolean hovered = ui.button(id + ":load", x, y, width, ROW, button -> load(profile));

		if (hovered) {
			ui.hint("Load this profile. What you have now is replaced, so save it first if you want to keep it");
		}

		canvas.outlinedRoundRect(x, y, width, ROW, 9, hovered ? Theme.CARD_HOVER : Theme.CARD,
				hovered ? Theme.OUTLINE_HOVER : Theme.OUTLINE);
		canvas.accentRoundRect(x + 7, centerY - TILE / 2, TILE, TILE, 7, 0, 0.8F);
		canvas.icon(Icon.FOLDER, x + 7 + TILE / 2, centerY, 12, Theme.onAccent());

		float left = x + TILE + 15;
		float textWidth = width - TILE - 15 - 4 * ICON_GAP - 12;
		canvas.text(canvas.fit(profile, TextStyle.STRONG, textWidth), left, centerY - 6, TextStyle.STRONG, Theme.TEXT);
		canvas.text(canvas.fit(mine ? "Loaded whenever " + account + " starts the game" : "Click to load", TextStyle.SMALL,
				textWidth), left, centerY + 7, TextStyle.SMALL, Theme.TEXT_MUTED);

		float right = x + width - 18;
		Buttons.icon(ui, id + ":account", Icon.PLAYER, right - 3 * ICON_GAP, centerY, mine ? Theme.highlight() : Theme.TEXT_MUTED,
				mine ? "Stop loading this for " + account : "Load this whenever " + account + " starts the game",
				() -> store.assign(account, mine ? null : profile));
		Buttons.icon(ui, id + ":overwrite", Icon.SAVE, right - 2 * ICON_GAP, centerY, Theme.TEXT_MUTED,
				"Save what you have now over this profile", () -> save(profile));
		Buttons.icon(ui, id + ":copy", Icon.COPY, right - ICON_GAP, centerY, Theme.TEXT_MUTED,
				"Copy this profile as text, to send it to somebody", () -> copy(profile));
		Buttons.icon(ui, id + ":delete", Icon.TRASH, right, centerY, Theme.TEXT_MUTED, "Delete this profile",
				() -> store.delete(profile));
	}

	private static String account() {
		return Minecraft.getInstance().getUser().getName();
	}

	/** Saves the current configuration under the typed name. */
	public void saveTyped() {
		String typed = name.text().strip();

		if (!ProfileStore.isValidName(typed)) {
			Bloodlust.toasts().warn("That name won't work", "Use letters, numbers, spaces, - and _");
			return;
		}

		save(typed);
		name.set("");
	}

	private void save(String profile) {
		store.save(profile);
		Bloodlust.toasts().tell(Icon.SAVE, "Profile saved", profile);
	}

	private void load(String profile) {
		if (store.load(profile)) {
			Bloodlust.toasts().tell(Icon.FOLDER, "Profile loaded", profile);
		} else {
			Bloodlust.toasts().warn("Could not load the profile", profile);
		}
	}

	private void copy(String profile) {
		store.export(profile).ifPresentOrElse(text -> {
			Minecraft.getInstance().keyboardHandler.setClipboard(text);
			Bloodlust.toasts().tell(Icon.COPY, "Profile copied", "Paste it anywhere as text");
		}, () -> Bloodlust.toasts().warn("Could not read the profile", profile));
	}

	private void paste() {
		String typed = name.isBlank() ? "Imported" : name.text().strip();

		if (!ProfileStore.isValidName(typed)) {
			Bloodlust.toasts().warn("That name won't work", "Use letters, numbers, spaces, - and _");
		} else if (store.names().stream().anyMatch(typed::equalsIgnoreCase)) {
			Bloodlust.toasts().warn("There is a profile called " + typed, "Type another name first");
		} else if (store.importFrom(typed, Minecraft.getInstance().keyboardHandler.getClipboard())) {
			name.set("");
			Bloodlust.toasts().tell(Icon.IMPORT, "Profile added", typed);
		} else {
			Bloodlust.toasts().warn("That is not a profile", "Copy the text of a profile first");
		}
	}

	public void scroll(double notches) {
		scroll.scroll(notches);
	}
}
