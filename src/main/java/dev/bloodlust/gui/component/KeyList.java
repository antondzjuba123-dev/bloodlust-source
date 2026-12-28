package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.ModuleManager;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** The page with every key that is in use. Typing finds the modules that have none yet. */
public final class KeyList {
	private static final float FIELD_HEIGHT = 24;
	private static final float ROW = 36;
	private static final float GAP = 6;
	private static final float TILE = 22;
	private static final int MAX_SEARCH_LENGTH = 40;

	private final ModuleManager modules;
	private final KeyCapture keys;
	private final ScrollArea scroll = new ScrollArea();
	public final TextField name = new TextField("keys", Icon.SEARCH, "Find a module to give it a key", MAX_SEARCH_LENGTH);

	public KeyList(ModuleManager modules, KeyCapture keys) {
		this.modules = modules;
		this.keys = keys;
	}

	public void draw(Ui ui, float x, float y, float width, float height) {
		name.draw(ui, x, y, width, FIELD_HEIGHT);
		List<Module> shown = name.isBlank() ? bound() : modules.search(name.text());
		float top = y + FIELD_HEIGHT + 10;

		if (shown.isEmpty()) {
			float centerX = x + width / 2;
			ui.canvas.textCentered(name.isBlank() ? "No module has a key yet" : "No module is called that", centerX, top + 44,
					TextStyle.STRONG, Theme.TEXT);
			ui.canvas.textCentered("Type the name of a module, click it and press a key", centerX, top + 60, TextStyle.SMALL,
					Theme.TEXT_MUTED);
			return;
		}

		float rowY = scroll.begin(ui, x, top, width, height - FIELD_HEIGHT - 10);

		for (int i = 0; i < shown.size(); i++) {
			drawRow(ui, shown.get(i), x, rowY + i * (ROW + GAP), width);
		}

		scroll.end(ui, shown.size() * (ROW + GAP));
	}

	private void drawRow(Ui ui, Module module, float x, float y, float width) {
		Canvas canvas = ui.canvas;
		float centerY = y + ROW / 2;
		boolean waiting = keys.isWaiting(module);
		boolean bound = module.key() != Module.NO_KEY;
		boolean hovered = ui.button(KeyCapture.controlId(module), x, y, width, ROW, button -> keys.press(module, button));

		if (hovered) {
			ui.hint("Click and press a key, right-click to remove it");
		}

		canvas.outlinedRoundRect(x, y, width, ROW, 9, hovered ? Theme.CARD_HOVER : Theme.CARD,
				waiting ? Theme.primary() : hovered ? Theme.OUTLINE_HOVER : Theme.OUTLINE);
		canvas.roundRect(x + 7, centerY - TILE / 2, TILE, TILE, 7, Theme.TILE);
		canvas.icon(module.icon(), x + 7 + TILE / 2, centerY, 12, module.isEnabled() ? Theme.highlight() : Theme.TEXT_MUTED);

		String key = waiting ? "Press a key" : bound ? KeyRow.nameOf(module.key()) : "Set key";
		float capX = x + width - 10 - KeyRow.capWidth(canvas, key);
		KeyRow.drawCap(canvas, key, capX, centerY, hovered || waiting ? Theme.CHIP_HOVER : Theme.CHIP,
				waiting ? Theme.highlight() : bound ? Theme.TEXT : Theme.TEXT_MUTED);

		float left = x + TILE + 15;
		String others = bound ? namesOnSameKey(module) : "";
		String detail = !others.isEmpty() ? "Same key as " + others : module.usesHeldKey() ? "Works while you hold the key"
				: module.description();
		canvas.text(canvas.fit(module.name(), TextStyle.STRONG, capX - left - 8), left, centerY - 6, TextStyle.STRONG, Theme.TEXT);
		canvas.text(canvas.fit(detail, TextStyle.SMALL, capX - left - 8), left, centerY + 7, TextStyle.SMALL,
				others.isEmpty() ? Theme.TEXT_MUTED : Theme.WARNING);
	}

	private String namesOnSameKey(Module module) {
		return modules.all().stream().filter(other -> other != module && other.key() == module.key()).map(Module::name)
				.collect(Collectors.joining(", "));
	}

	private List<Module> bound() {
		return modules.all().stream().filter(module -> module.key() != Module.NO_KEY)
				.sorted(Comparator.comparing(module -> KeyRow.nameOf(module.key()))).toList();
	}

	/** How many modules have a key. */
	public int count() {
		return (int) modules.all().stream().filter(module -> module.key() != Module.NO_KEY).count();
	}

	public void scroll(double notches) {
		scroll.scroll(notches);
	}
}
