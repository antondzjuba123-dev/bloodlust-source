package dev.bloodlust.gui.render;

/** A rectangle on the screen, in canvas units. */
public record Area(float x, float y, float width, float height) {
	/** The smallest rectangle around both. */
	Area with(Area other) {
		float left = Math.min(x, other.x);
		float top = Math.min(y, other.y);
		return new Area(left, top, Math.max(x + width, other.x + other.width) - left,
				Math.max(y + height, other.y + other.height) - top);
	}
}
