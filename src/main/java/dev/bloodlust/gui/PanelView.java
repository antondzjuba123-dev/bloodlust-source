package dev.bloodlust.gui;

import dev.bloodlust.gui.component.CategoryPanel;
import dev.bloodlust.gui.component.KeyCapture;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.ModuleManager;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * The menu's main view: one floating panel for each category, which can be dragged around and rolled up. While something
 * is typed in the search box, a single panel with the matches takes their place.
 */
final class PanelView {
	private static final float RESULTS_WIDTH = 240;
	private static final float BOTTOM_MARGIN = 24;
	/** How far the mouse has to travel before a press on a header counts as moving the panel instead of a click. */
	private static final float MOVE_THRESHOLD = 3;

	private final PanelLayout layout;
	private final Map<Category, CategoryPanel> panels = new EnumMap<>(Category.class);
	private final CategoryPanel results = new CategoryPanel();
	/** Back to front. The panel that was used last is drawn last, so it is on top. */
	private final List<Category> stacking = new ArrayList<>(List.of(Category.values()));

	private @Nullable Category pressed;
	private @Nullable Category moving;
	private float grabX;
	private float grabY;
	private float startX;
	private float startY;
	private boolean moved;

	PanelView(PanelLayout layout) {
		this.layout = layout;

		for (Category category : Category.values()) {
			panels.put(category, new CategoryPanel());
		}
	}

	/** @param found the modules that match what is typed, or null to show the category panels */
	void draw(Ui ui, ModuleManager modules, KeyCapture keys, @Nullable List<Module> found) {
		float screenWidth = ui.canvas.screenWidth();
		float screenHeight = ui.canvas.screenHeight();
		dragPanel(ui, screenWidth, screenHeight);

		if (found != null) {
			float x = Math.max(10, (screenWidth - RESULTS_WIDTH) / 2);
			results.draw(ui, "search", "Search results", Icon.SEARCH, found, x, PanelLayout.TOP,
					RESULTS_WIDTH, screenHeight - PanelLayout.TOP - BOTTOM_MARGIN, false, false, true, keys, button -> {
					});
			return;
		}

		for (Category category : List.copyOf(stacking)) {
			PanelLayout.Spot spot = layout.spot(category, screenWidth, screenHeight);
			float room = layout.roomBelow(category, screenWidth, screenHeight);
			float height = screenHeight - spot.y() - BOTTOM_MARGIN;
			panels.get(category).draw(ui, category.name(), category.label(), category.icon(), modules.in(category), spot.x(),
					spot.y(), PanelLayout.width(screenWidth), room < 0 ? height : Math.min(height, room), layout.isRolledUp(category),
					moving == category && moved, false, keys, button -> press(category, button));
		}
	}

	private void press(Category category, int mouseButton) {
		stacking.remove(category);
		stacking.add(category);

		if (mouseButton == Ui.RIGHT_BUTTON) {
			layout.toggleRolledUp(category);
		} else {
			pressed = category;
		}
	}

	/** Called right after a press: if it was on a header, the panel can now be dragged. */
	void startDrag(float mouseX, float mouseY, float screenWidth, float screenHeight) {
		if (pressed == null) {
			return;
		}

		PanelLayout.Spot spot = layout.spot(pressed, screenWidth, screenHeight);
		moving = pressed;
		pressed = null;
		grabX = mouseX - spot.x();
		grabY = mouseY - spot.y();
		startX = mouseX;
		startY = mouseY;
		moved = false;
	}

	private void dragPanel(Ui ui, float screenWidth, float screenHeight) {
		if (moving == null) {
			return;
		}

		if (!moved && Math.hypot(ui.mouseX - startX, ui.mouseY - startY) > MOVE_THRESHOLD) {
			moved = true;
		}

		if (moved) {
			PanelLayout.Spot kept = PanelLayout.keepOnScreen(ui.mouseX - grabX, ui.mouseY - grabY, screenWidth, screenHeight);
			layout.move(moving, kept.x(), kept.y());
		}
	}

	/** The mouse button went up. A press on a header that did not move anything rolls the panel up or down. */
	void release() {
		if (moving != null && !moved) {
			layout.toggleRolledUp(moving);
		}

		moving = null;
		pressed = null;
	}

	/** Scrolls the panel under the mouse. Returns whether there was one. */
	boolean scroll(float mouseX, float mouseY, double notches, boolean searching) {
		if (searching) {
			if (results.area().contains(mouseX, mouseY)) {
				results.scroll(notches);
				return true;
			}

			return false;
		}

		for (Category category : stacking.reversed()) {
			CategoryPanel panel = panels.get(category);

			if (panel.area().contains(mouseX, mouseY)) {
				panel.scroll(notches);
				return true;
			}
		}

		return false;
	}

	void resetLayout() {
		layout.reset();
	}
}
