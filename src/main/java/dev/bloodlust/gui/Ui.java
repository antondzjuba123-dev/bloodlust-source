package dev.bloodlust.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.gui.render.Canvas;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * Everything a component needs to draw one frame. Components register the areas they react to while they draw, so
 * layout lives in one place and clicks always match what is on screen.
 */
public final class Ui {
	public static final int LEFT_BUTTON = InputConstants.MOUSE_BUTTON_LEFT;
	public static final int RIGHT_BUTTON = InputConstants.MOUSE_BUTTON_RIGHT;

	public final Canvas canvas;
	public final float mouseX;
	public final float mouseY;
	/** Seconds since the previous frame. */
	public final float seconds;

	private final List<Region> regions = new ArrayList<>();
	private final Deque<Bounds> clips = new ArrayDeque<>();
	private boolean overClickable;
	private String hint = "";

	Ui(Canvas canvas, float mouseX, float mouseY, float seconds) {
		this.canvas = canvas;
		this.mouseX = mouseX;
		this.mouseY = mouseY;
		this.seconds = seconds;
	}

	public void clip(float x, float y, float width, float height) {
		Bounds bounds = new Bounds(x, y, width, height);
		clips.push(clips.isEmpty() ? bounds : bounds.intersect(clips.peek()));
		canvas.clip(x, y, width, height);
	}

	public void unclip() {
		clips.pop();
		canvas.unclip();
	}

	/** Makes an area clickable. Later areas sit on top of earlier ones. Returns whether the mouse is over it. */
	public boolean button(String id, float x, float y, float width, float height, PressHandler onPress) {
		return region(id, x, y, width, height, onPress, null);
	}

	/** Like {@link #button}, and keeps receiving the mouse position until the button is released. */
	public boolean draggable(String id, float x, float y, float width, float height, PressHandler onPress,
			DragHandler onDrag) {
		return region(id, x, y, width, height, onPress, onDrag);
	}

	private boolean region(String id, float x, float y, float width, float height, PressHandler onPress,
			@Nullable DragHandler onDrag) {
		Bounds bounds = new Bounds(x, y, width, height);

		if (!clips.isEmpty()) {
			bounds = bounds.intersect(clips.peek());
		}

		regions.add(new Region(id, bounds, onPress, onDrag));
		boolean hovered = bounds.contains(mouseX, mouseY);
		overClickable |= hovered;
		return hovered;
	}

	/** Explains what is under the mouse, at the bottom of the window. The last one to call this wins. */
	public void hint(String text) {
		hint = text;
	}

	String hint() {
		return hint;
	}

	boolean isOverClickable() {
		return overClickable;
	}

	Optional<Region> regionAt(float x, float y) {
		return regions.reversed().stream().filter(region -> region.bounds.contains(x, y)).findFirst();
	}

	Optional<Region> region(String id) {
		return regions.stream().filter(region -> region.id.equals(id)).findFirst();
	}

	@FunctionalInterface
	public interface PressHandler {
		void press(int mouseButton);
	}

	@FunctionalInterface
	public interface DragHandler {
		void drag(float mouseX);
	}

	record Region(String id, Bounds bounds, PressHandler onPress, @Nullable DragHandler onDrag) {
	}

	record Bounds(float x, float y, float width, float height) {
		boolean contains(float px, float py) {
			return px >= x && px < x + width && py >= y && py < y + height;
		}

		Bounds intersect(Bounds other) {
			float left = Math.max(x, other.x);
			float top = Math.max(y, other.y);
			float right = Math.min(x + width, other.x + other.width);
			float bottom = Math.min(y + height, other.y + other.height);
			return new Bounds(left, top, Math.max(0, right - left), Math.max(0, bottom - top));
		}
	}
}
