package dev.bloodlust.gui.render;

/** The type scale. Sizes must match tools/build_assets.py, which makes one font per pixel size. */
public enum TextStyle {
	SMALL("medium", 8),
	SMALL_STRONG("semibold", 8),
	BODY("medium", 10),
	STRONG("semibold", 10),
	TITLE("semibold", 14);

	final String face;
	final int size;

	TextStyle(String face, int size) {
		this.face = face;
		this.size = size;
	}
}
