package dev.bloodlust.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.component.Buttons;
import dev.bloodlust.gui.render.Area;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.FrameClock;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.hud.HudLayout;
import dev.bloodlust.hud.HudPanel;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Puts frames around the panels on the screen, so that you can drag them somewhere else. */
public final class HudEditScreen extends Screen {
	private static final String HELP = "Drag to move \u00B7 arrow keys nudge \u00B7 scroll to fade \u00B7 right-click to put back";
	private static final String RESET = "Put everything back";
	private static final String DONE = "Done";
	private static final float MARGIN = 6;
	private static final float SNAP = 4;
	/** A click moves the mouse a little as well. */
	private static final float DRAG_STARTS = 2;
	private static final float BUTTON_HEIGHT = 18;
	private static final float NUDGE = 1;
	private static final float BIG_NUDGE = 10;
	/** Stands for "no guide line", as no screen position is not a number. */
	private static final float NO_LINE = Float.NaN;

	private final HudLayout layout;
	private final @Nullable Screen parent;
	private final FrameClock clock = new FrameClock();
	private @Nullable Ui frame;
	private @Nullable Grab grab;
	/** The panel that was clicked last, which the arrow keys move. */
	private @Nullable HudPanel selected;
	private float guideX = NO_LINE;
	private float guideY = NO_LINE;

	/** @param parent the screen to go back to, or null for the game */
	public HudEditScreen(HudLayout layout, @Nullable Screen parent) {
		super(Component.literal("Move the panels"));
		this.layout = layout;
		this.parent = parent;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	@Override
	public void removed() {
		Bloodlust.saveConfig();
	}

	/** The world and the panels stay as clear as they are in the game. */
	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
	}

	@Override
	public void render(GuiGraphics graphics, int guiMouseX, int guiMouseY, float partialTick) {
		Canvas canvas = new Canvas(minecraft, graphics);
		Window window = minecraft.getWindow();
		float mouseX = toCanvas(minecraft.mouseHandler.getScaledXPos(window));
		float mouseY = toCanvas(minecraft.mouseHandler.getScaledYPos(window));
		Ui ui = new Ui(canvas, mouseX, mouseY, clock.next());

		if (grab != null) {
			grab.drag(canvas, mouseX, mouseY);
		}

		canvas.begin(0, 0);

		for (HudPanel panel : HudPanel.values()) {
			Area drawn = layout.area(panel);
			Area area = drawn != null ? drawn : layout.sample(panel, canvas);

			if (area != null) {
				drawFrame(ui, panel, area, drawn == null);
			}
		}

		drawGuides(canvas);
		drawHelp(ui);
		canvas.end();

		if (ui.isOverClickable()) {
			graphics.requestCursor(CursorTypes.POINTING_HAND);
		}

		frame = ui;
	}

	private void drawFrame(Ui ui, HudPanel panel, Area area, boolean sample) {
		Canvas canvas = ui.canvas;
		boolean hovered = ui.button("hud:" + panel.name(), area.x(), area.y(), area.width(), area.height(),
				button -> press(panel, area, button, ui));
		boolean held = grab != null && grab.panel == panel;

		if (sample) {
			canvas.roundRect(area.x(), area.y(), area.width(), area.height(), 7, Theme.HUD);
			canvas.textCentered(panel.label(), area.x() + area.width() / 2, area.y() + area.height() / 2, TextStyle.SMALL_STRONG,
					Theme.TEXT_MUTED);
		}

		int color = held || hovered || panel == selected ? Theme.highlight() : Theme.fade(Theme.TEXT_MUTED, 0.6F);
		canvas.rect(area.x() - 1, area.y() - 1, area.width() + 2, 1, color);
		canvas.rect(area.x() - 1, area.y() + area.height(), area.width() + 2, 1, color);
		canvas.rect(area.x() - 1, area.y(), 1, area.height(), color);
		canvas.rect(area.x() + area.width(), area.y(), 1, area.height(), color);

		// Panels you made see-through say so, and the one under the mouse says how to change it.
		int opacity = layout.opacity(panel);

		if (opacity < 100 || hovered) {
			canvas.text(opacity + "%", area.x(), Math.max(6, area.y() - 7), TextStyle.SMALL, color);
		}
	}

	/** Lines through the edges and centres that the panel being dragged has lined up with. */
	private void drawGuides(Canvas canvas) {
		int color = Theme.fade(Theme.highlight(), 0.7F);

		if (!Float.isNaN(guideX)) {
			canvas.rect(guideX - 0.5F, 0, 1, canvas.screenHeight(), color);
		}

		if (!Float.isNaN(guideY)) {
			canvas.rect(0, guideY - 0.5F, canvas.screenWidth(), 1, color);
		}
	}

	private void press(HudPanel panel, Area area, int button, Ui ui) {
		selected = panel;

		if (button == Ui.RIGHT_BUTTON) {
			layout.reset(panel);
		} else {
			grab = new Grab(panel, area, ui.mouseX, ui.mouseY, layout.shiftX(panel, ui.canvas), layout.shiftY(panel, ui.canvas));
		}
	}

	/** Sits in the middle of the screen, where there are no panels. */
	private void drawHelp(Ui ui) {
		Canvas canvas = ui.canvas;
		float resetWidth = Buttons.textWidth(canvas, RESET);
		float buttons = resetWidth + 6 + Buttons.textWidth(canvas, DONE);
		float width = Math.max(buttons, canvas.textWidth(HELP, TextStyle.SMALL)) + 20;
		float x = (canvas.screenWidth() - width) / 2;
		float y = canvas.screenHeight() * 0.32F;
		canvas.outlinedRoundRect(x, y, width, 46, 9, Theme.WINDOW, Theme.OUTLINE);
		canvas.textCentered(HELP, x + width / 2, y + 12, TextStyle.SMALL, Theme.TEXT);
		float left = x + (width - buttons) / 2;
		Buttons.text(ui, "hud:reset", RESET, left, y + 22, BUTTON_HEIGHT, layout::resetAll);
		Buttons.text(ui, "hud:done", DONE, left + resetWidth + 6, y + 22, BUTTON_HEIGHT, this::onClose);
	}

	private float toCanvas(double gui) {
		Window window = minecraft.getWindow();
		return (float) gui * window.getGuiScale() / Canvas.fitScale(window);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (frame == null || event.button() != Ui.LEFT_BUTTON && event.button() != Ui.RIGHT_BUTTON) {
			return false;
		}

		Optional<Ui.Region> hit = frame.regionAt(toCanvas(event.x()), toCanvas(event.y()));
		hit.ifPresent(region -> {
			region.onPress().press(event.button());
			Sounds.click();
		});
		return hit.isPresent();
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		grab = null;
		guideX = NO_LINE;
		guideY = NO_LINE;
		return super.mouseReleased(event);
	}

	/** The wheel over a panel makes it more or less see-through. */
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (frame == null || scrollY == 0) {
			return false;
		}

		Optional<Ui.Region> hit = frame.regionAt(toCanvas(mouseX), toCanvas(mouseY));

		for (HudPanel panel : HudPanel.values()) {
			if (hit.isPresent() && hit.get().id().equals("hud:" + panel.name())) {
				layout.changeOpacity(panel, scrollY > 0 ? 1 : -1);
				selected = panel;
				return true;
			}
		}

		return false;
	}

	/** The arrow keys move the panel that was clicked last by one unit, or by ten with Shift held. */
	@Override
	public boolean keyPressed(KeyEvent event) {
		if (selected != null && frame != null) {
			float step = event.hasShiftDown() ? BIG_NUDGE : NUDGE;
			float dx = switch (event.key()) {
				case InputConstants.KEY_LEFT -> -step;
				case InputConstants.KEY_RIGHT -> step;
				default -> 0;
			};
			float dy = switch (event.key()) {
				case InputConstants.KEY_UP -> -step;
				case InputConstants.KEY_DOWN -> step;
				default -> 0;
			};

			if (dx != 0 || dy != 0) {
				Canvas canvas = frame.canvas;
				layout.move(selected, layout.shiftX(selected, canvas) + dx, layout.shiftY(selected, canvas) + dy, canvas);
				return true;
			}
		}

		return super.keyPressed(event);
	}

	/** Where on one axis the panel ends up, and the line it clings to, if there is one. */
	private record Snapped(float position, float line) {
	}

	/**
	 * Keeps a panel on the screen, and pulls it to a line when it is close to one. The screen has lines at the margins and
	 * in the middle. Every other panel adds lines at its start, middle and end, so that panels can be lined up.
	 */
	private static Snapped snap(float position, float size, float room, List<Float> others) {
		float closest = SNAP;
		float shift = 0;
		float line = NO_LINE;
		// Each pair is a point on the panel, and the screen line it is pulled to.
		float[][] screen = {{0, MARGIN}, {size / 2, room / 2}, {size, room - MARGIN}};

		for (float[] pair : screen) {
			float gap = pair[1] - (position + pair[0]);

			if (Math.abs(gap) < closest) {
				closest = Math.abs(gap);
				shift = gap;
				line = pair[1];
			}
		}

		for (float other : others) {
			for (float point : new float[] {0, size / 2, size}) {
				float gap = other - (position + point);

				if (Math.abs(gap) < closest) {
					closest = Math.abs(gap);
					shift = gap;
					line = other;
				}
			}
		}

		return new Snapped(Math.clamp(position + shift, 0, Math.max(0, room - size)), line);
	}

	/** The start, middle and end of every other panel on the screen, along one axis. */
	private List<Float> linesOfOthers(HudPanel except, Canvas canvas, boolean across) {
		List<Float> lines = new ArrayList<>();

		for (HudPanel panel : HudPanel.values()) {
			Area drawn = layout.area(panel);
			Area area = drawn != null ? drawn : layout.sample(panel, canvas);

			if (panel != except && area != null) {
				float start = across ? area.x() : area.y();
				float size = across ? area.width() : area.height();
				lines.addAll(List.of(start, start + size / 2, start + size));
			}
		}

		return lines;
	}

	/** A panel that is being dragged, with where everything was at the start. */
	private final class Grab {
		final HudPanel panel;
		private final Area area;
		private final float mouseX;
		private final float mouseY;
		private final float shiftX;
		private final float shiftY;
		private boolean moving;

		Grab(HudPanel panel, Area area, float mouseX, float mouseY, float shiftX, float shiftY) {
			this.panel = panel;
			this.area = area;
			this.mouseX = mouseX;
			this.mouseY = mouseY;
			this.shiftX = shiftX;
			this.shiftY = shiftY;
		}

		void drag(Canvas canvas, float nowX, float nowY) {
			moving |= Math.hypot(nowX - mouseX, nowY - mouseY) > DRAG_STARTS;

			if (moving) {
				Snapped x = snap(area.x() + nowX - mouseX, area.width(), canvas.screenWidth(), linesOfOthers(panel, canvas, true));
				Snapped y = snap(area.y() + nowY - mouseY, area.height(), canvas.screenHeight(), linesOfOthers(panel, canvas, false));
				guideX = x.line();
				guideY = y.line();
				layout.move(panel, shiftX + x.position() - area.x(), shiftY + y.position() - area.y(), canvas);
			}
		}
	}
}
