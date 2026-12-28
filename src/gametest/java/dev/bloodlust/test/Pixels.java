package dev.bloodlust.test;

import java.awt.image.BufferedImage;

/** Looks for colours in a screenshot. */
final class Pixels {
	private Pixels() {
	}

	/** Pixels that are almost exactly this colour. */
	static int count(BufferedImage image, int rgb) {
		return count(image, rgb, 24);
	}

	/** Pixels close to this colour. The tolerance is for red, green and blue together. */
	static int count(BufferedImage image, int rgb, int tolerance) {
		int found = 0;

		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				found += difference(image.getRGB(x, y), rgb) < tolerance ? 1 : 0;
			}
		}

		return found;
	}

	/** Pixels that are clearly different in the two pictures. */
	static int changed(BufferedImage before, BufferedImage after) {
		int found = 0;

		for (int y = 0; y < before.getHeight(); y++) {
			for (int x = 0; x < before.getWidth(); x++) {
				found += difference(before.getRGB(x, y), after.getRGB(x, y)) > 40 ? 1 : 0;
			}
		}

		return found;
	}

	/** Red, green and blue together. */
	private static int difference(int one, int other) {
		return Math.abs((one >> 16 & 255) - (other >> 16 & 255)) + Math.abs((one >> 8 & 255) - (other >> 8 & 255))
				+ Math.abs((one & 255) - (other & 255));
	}

	/** Average brightness of a patch of ground below the crosshair. */
	static double groundBrightness(BufferedImage image) {
		return brightness(image, image.getWidth() * 3 / 10, image.getHeight() * 6 / 10, image.getWidth() * 6 / 10,
				image.getHeight() * 8 / 10);
	}

	/** Average brightness of the whole picture. */
	static double brightness(BufferedImage image) {
		return brightness(image, 0, 0, image.getWidth(), image.getHeight());
	}

	private static double brightness(BufferedImage image, int left, int top, int right, int bottom) {
		double total = 0;

		for (int y = top; y < bottom; y++) {
			for (int x = left; x < right; x++) {
				int pixel = image.getRGB(x, y);
				total += (pixel >> 16 & 255) + (pixel >> 8 & 255) + (pixel & 255);
			}
		}

		return total / (bottom - top) / (right - left);
	}
}
