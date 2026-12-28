package dev.bloodlust.gui;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import org.jspecify.annotations.Nullable;

/** The entries in the sidebar: one per category, then the pages about everything. */
enum Tab {
	COMBAT(Category.COMBAT),
	MOVEMENT(Category.MOVEMENT),
	PLAYER(Category.PLAYER),
	WORLD(Category.WORLD),
	VISUALS(Category.VISUALS),
	ONLINE(Category.ONLINE),
	FAVOURITES("Favourites", Icon.STAR),
	ACTIVE("Active", Icon.ACTIVE),
	PEOPLE("People", Icon.PEOPLE),
	WAYPOINTS("Waypoints", Icon.WAYPOINTS),
	PROFILES("Profiles", Icon.FOLDER),
	KEYS("Keys", Icon.KEYBOARD),
	APPEARANCE("Appearance", Icon.APPEARANCE);

	final String label;
	final Icon icon;
	final @Nullable Category category;

	Tab(Category category) {
		this.label = category.label();
		this.icon = category.icon();
		this.category = category;
	}

	Tab(String label, Icon icon) {
		this.label = label;
		this.icon = icon;
		this.category = null;
	}
}
