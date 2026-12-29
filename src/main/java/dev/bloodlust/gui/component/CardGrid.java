package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.module.Module;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Module tiles, as many next to each other as there is room for. */
public final class CardGrid {
	private static final float GAP = 8;
	private static final float MIN_CARD_WIDTH = 116;

	private final Map<Module, ModuleCard> cards;

	public CardGrid(List<Module> modules) {
		cards = modules.stream().collect(Collectors.toMap(Function.identity(), ModuleCard::new));
	}

	/**
	 * @param viewTop where the visible part of the page starts. Tiles outside of it are left out, as there can be hundreds.
	 * @param showCategory whether the tiles name their category, for pages that mix categories
	 * @param onOpen opens the page with a module's settings
	 * @return how tall all tiles are together
	 */
	public float draw(Ui ui, List<Module> modules, float x, float y, float width, float viewTop, float viewHeight,
			boolean showCategory, Consumer<Module> onOpen) {
		int columns = Math.max(2, (int) ((width + GAP) / (MIN_CARD_WIDTH + GAP)));
		float cardWidth = (width - (columns - 1) * GAP) / columns;
		float step = ModuleCard.HEIGHT + GAP;

		for (int i = 0; i < modules.size(); i++) {
			float top = y + i / columns * step;

			if (top + ModuleCard.HEIGHT > viewTop && top < viewTop + viewHeight) {
				Module module = modules.get(i);
				cards.get(module).draw(ui, x + i % columns * (cardWidth + GAP), top, cardWidth, showCategory,
						() -> onOpen.accept(module));
			}
		}

		return (modules.size() + columns - 1) / columns * step - GAP;
	}
}
