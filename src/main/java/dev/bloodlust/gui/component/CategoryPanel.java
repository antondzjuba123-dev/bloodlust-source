package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Module;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A floating panel with a header and a list of modules, like the ones a hacked client puts one per category. The header
 * moves it and rolls it up, the list scrolls if the panel does not fit on the screen.
 */
public final class CategoryPanel {
	public static final float HEADER = 24;
	private static final float RADIUS = 6;
	private static final float SIDE = 4;

	/** Where the panel was drawn, in canvas units. */
	public record Area(float x, float y, float width, float height) {
		public boolean contains(float px, float py) {
			return px >= x && px < x + width && py >= y && py < y + height;
		}
	}

	private final Map<Module, PanelModuleRow> rows = new HashMap<>();
	private final ScrollArea scroll = new ScrollArea(1);
	private final Smooth unrolled = new Smooth(1, 15);
	private final Smooth hover = new Smooth(0, 16);
	private Area area = new Area(0, 0, 0, 0);

	public Area area() {
		return area;
	}

	public void scroll(double notches) {
		scroll.scroll(notches);
	}

	/**
	 * @param id used for the controls of the header, which is "panel:" followed by it
	 * @param maxHeight the most the panel may take, header included
	 * @param rolledUp whether only the header shows
	 * @param lifted whether it is being moved right now
	 * @param showCategory whether each row names its category, for lists that mix categories
	 * @param onHeader what a press on the header does
	 */
	public void draw(Ui ui, String id, String title, Icon icon, List<Module> modules, float x, float y, float width,
			float maxHeight, boolean rolledUp, boolean lifted, boolean showCategory, KeyCapture keys,
			Ui.PressHandler onHeader) {
		Canvas canvas = ui.canvas;
		float shown = unrolled.update(rolledUp ? 0 : 1, ui.seconds);
		float rowWidth = width - 2 * SIDE;

		float content = 0;

		for (Module module : modules) {
			content += rowOf(module).height(canvas, rowWidth);
		}

		float wanted = Math.min(content + 8, Math.max(0, maxHeight - HEADER));
		float body = wanted * shown;
		float height = HEADER + body;
		area = new Area(x, y, width, height);

		boolean overHeader = ui.button("panel:" + id + ":header", x, y, width, HEADER, onHeader);
		float h = hover.update(overHeader || lifted ? 1 : 0, ui.seconds);

		if (overHeader) {
			ui.hint("Drag to move this panel, click to roll it up");
		}

		canvas.shadow(x, y + 3, width, height, lifted ? 18 : 12, Theme.fade(Theme.SHADOW, lifted ? 1 : 0.8F));
		canvas.outlinedRoundRect(x, y, width, height, RADIUS, Theme.WINDOW, Theme.mix(Theme.OUTLINE, Theme.OUTLINE_HOVER, h));
		drawHeader(canvas, title, icon, modules, x, y, width, h, shown, body >= 1);

		if (body < 1) {
			return;
		}

		float top = scroll.begin(ui, x + SIDE, y + HEADER + 3, rowWidth, body - 6);
		float rowY = top;

		for (Module module : modules) {
			PanelModuleRow row = rowOf(module);
			row.draw(ui, x + SIDE, rowY, rowWidth, showCategory, keys.isWaiting(module),
					button -> keys.press(module, button));
			rowY += row.height(canvas, rowWidth);
		}

		scroll.end(ui, rowY - top);
	}

	private void drawHeader(Canvas canvas, String title, Icon icon, List<Module> modules, float x, float y, float width,
			float hover, float unrolled, boolean hasBody) {
		float centerY = y + HEADER / 2;
		int fill = Theme.mix(Theme.SIDEBAR, Theme.CARD_HOVER, hover);
		canvas.roundRect(x + 1, y + 1, width - 2, HEADER - (hasBody ? 1 : 2), RADIUS - 1, fill);

		if (hasBody) {
			// Straight corners where the header meets the list.
			canvas.rect(x + 1, y + HEADER - RADIUS, width - 2, RADIUS, fill);
			canvas.rect(x + 1, y + HEADER, width - 2, 0.5F, Theme.OUTLINE);
		}

		canvas.icon(icon, x + 14, centerY, 12, Theme.TEXT_MUTED);
		canvas.text(title, x + 25, centerY, TextStyle.STRONG, Theme.TEXT);

		// A minus while the list is open, a plus while it is rolled up.
		float signX = x + width - 13;
		int sign = Theme.mix(Theme.TEXT_MUTED, Theme.TEXT, hover);
		canvas.rect(signX - 3, centerY - 0.5F, 6, 1, sign);
		canvas.rect(signX - 0.5F, centerY - 3, 1, 6, Theme.fade(sign, 1 - unrolled));

		long on = modules.stream().filter(Module::isEnabled).count();

		if (on > 0) {
			canvas.textRight(Long.toString(on), x + width - 23, centerY, TextStyle.SMALL, Theme.TEXT_MUTED);
		}
	}

	private PanelModuleRow rowOf(Module module) {
		return rows.computeIfAbsent(module, PanelModuleRow::new);
	}
}
