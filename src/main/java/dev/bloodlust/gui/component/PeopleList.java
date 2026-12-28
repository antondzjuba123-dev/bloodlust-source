package dev.bloodlust.gui.component;

import dev.bloodlust.config.PeopleStore;
import dev.bloodlust.config.PeopleStore.Person;
import dev.bloodlust.config.Relation;
import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import java.util.List;

/** The page with your friends and targets. */
public final class PeopleList {
	private static final float FIELD_HEIGHT = 24;
	private static final float BUTTON_WIDTH = 76;
	private static final float ROW = 36;
	private static final float GAP = 6;
	private static final float TILE = 22;
	/** The longest name an account can have. */
	private static final int MAX_NAME_LENGTH = 16;

	private final PeopleStore store;
	private final ScrollArea scroll = new ScrollArea();
	public final TextField name = new TextField("person", Icon.ADD_PERSON, "Name of a player", MAX_NAME_LENGTH);

	public PeopleList(PeopleStore store) {
		this.store = store;
	}

	public void draw(Ui ui, float x, float y, float width, float height) {
		float buttons = 2 * BUTTON_WIDTH + 12;
		name.draw(ui, x, y, width - buttons, FIELD_HEIGHT);
		Buttons.accent(ui, "person:friend", Icon.PLUS, "Friend", x + width - 2 * BUTTON_WIDTH - 6, y, BUTTON_WIDTH,
				FIELD_HEIGHT, () -> add(Relation.FRIEND));
		Buttons.accent(ui, "person:target", Icon.TARGET, "Target", x + width - BUTTON_WIDTH, y, BUTTON_WIDTH, FIELD_HEIGHT,
				() -> add(Relation.TARGET));

		List<Person> people = store.all();
		float top = y + FIELD_HEIGHT + 10;

		if (people.isEmpty()) {
			float centerX = x + width / 2;
			ui.canvas.textCentered("Nobody is on the list yet", centerX, top + 44, TextStyle.STRONG, Theme.TEXT);
			ui.canvas.textCentered("Friends are never attacked. Targets are attacked first", centerX, top + 60,
					TextStyle.SMALL, Theme.TEXT_MUTED);
			return;
		}

		float rowY = scroll.begin(ui, x, top, width, height - FIELD_HEIGHT - 10);

		for (int i = 0; i < people.size(); i++) {
			drawRow(ui, people.get(i), "person:" + i, x, rowY + i * (ROW + GAP), width);
		}

		scroll.end(ui, people.size() * (ROW + GAP));
	}

	private void drawRow(Ui ui, Person person, String id, float x, float y, float width) {
		Canvas canvas = ui.canvas;
		float centerY = y + ROW / 2;
		boolean friend = person.relation() == Relation.FRIEND;
		canvas.outlinedRoundRect(x, y, width, ROW, 9, Theme.CARD, Theme.OUTLINE);
		canvas.roundRect(x + 7, centerY - TILE / 2, TILE, TILE, 7, person.relation().color());
		canvas.icon(friend ? Icon.HEART : Icon.TARGET, x + 7 + TILE / 2, centerY, 12, Theme.TEXT_ON_ACCENT);

		float left = x + TILE + 15;
		float textWidth = width - TILE - 15 - 60;
		canvas.text(canvas.fit(person.name(), TextStyle.STRONG, textWidth), left, centerY - 6, TextStyle.STRONG, Theme.TEXT);
		canvas.text(person.relation().label(), left, centerY + 7, TextStyle.SMALL, Theme.TEXT_MUTED);

		Relation other = friend ? Relation.TARGET : Relation.FRIEND;
		Buttons.icon(ui, id + ":change", friend ? Icon.TARGET : Icon.HEART, x + width - 42, centerY, Theme.TEXT_MUTED,
				friend ? "Make this player a target" : "Make this player a friend", () -> store.set(person.name(), other));
		Buttons.icon(ui, id + ":delete", Icon.TRASH, x + width - 18, centerY, Theme.TEXT_MUTED, "Take this player off the list",
				() -> store.remove(person.name()));
	}

	/** Puts the typed name on the list. */
	public void add(Relation relation) {
		if (!name.isBlank()) {
			store.set(name.text().strip(), relation);
			name.set("");
		}
	}

	public void scroll(double notches) {
		scroll.scroll(notches);
	}
}
