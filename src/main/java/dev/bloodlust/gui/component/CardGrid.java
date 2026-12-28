package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.module.Module;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Module cards in two columns, or in one if there is no room for two. Every card keeps its column, so opening one only
 * moves the cards below it.
 */
public final class CardGrid {
	private static final float GAP = 8;
	private static final float MIN_WIDTH_FOR_TWO = 370;

	private final Map<Module, ModuleCard> cards;
	private final KeyCapture keys;

	public CardGrid(List<Module> modules, KeyCapture keys) {
		this.keys = keys;
		cards = modules.stream().collect(Collectors.toMap(Function.identity(), ModuleCard::new));
	}

	public boolean anyOpened(List<Module> modules) {
		return modules.stream().anyMatch(module -> cards.get(module).isOpened());
	}

	public void setOpened(List<Module> modules, boolean opened) {
		modules.forEach(module -> cards.get(module).setOpened(opened));
	}

	/**
	 * @param showCategory whether to name the category in front of each description, for pages that mix categories
	 * @return the height of the tallest column
	 */
	public float draw(Ui ui, List<Module> modules, float x, float y, float width, boolean showCategory) {
		int columns = width >= MIN_WIDTH_FOR_TWO ? 2 : 1;
		float cardWidth = (width - (columns - 1) * GAP) / columns;
		float[] heights = new float[columns];

		for (int i = 0; i < modules.size(); i++) {
			Module module = modules.get(i);
			ModuleCard card = cards.get(module);
			card.showCategory(showCategory);
			int column = i % columns;
			card.draw(ui, x + column * (cardWidth + GAP), y + heights[column], cardWidth, keys.isWaiting(module),
					button -> keys.press(module, button));
			heights[column] += card.height(ui.canvas, cardWidth) + GAP;
		}

		return columns == 1 ? heights[0] : Math.max(heights[0], heights[1]);
	}
}
