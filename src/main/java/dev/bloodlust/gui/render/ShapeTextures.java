package dev.bloodlust.gui.render;

import com.mojang.blaze3d.platform.NativeImage;
import dev.bloodlust.Bloodlust;
import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleUnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Small white textures made on demand at the exact pixel size they are drawn at, which keeps rounded corners
 * smooth at any GUI scale. They are tinted when drawn, so one texture serves every colour. The row and the column in the
 * middle can be stretched, see {@link NineSlice}.
 */
final class ShapeTextures {
	private static final Map<Integer, Identifier> DISCS = new HashMap<>();
	private static final Map<Integer, Identifier> FALLOFFS = new HashMap<>();

	private ShapeTextures() {
	}

	/** Width and height of a texture with corners of {@code radius} pixels. */
	static int size(int radius) {
		return 2 * radius + 1;
	}

	/** A filled circle with an anti-aliased edge. Without a radius it is a single pixel, for plain rectangles. */
	static Identifier disc(int radius) {
		return DISCS.computeIfAbsent(radius, r -> paint("disc_" + r, r, distance -> Math.max(r, 0.5) - distance + 0.5));
	}

	/** A circle that fades out smoothly from the middle to the edge, for shadows. */
	static Identifier falloff(int radius) {
		return FALLOFFS.computeIfAbsent(radius, r -> paint("falloff_" + r, r, distance -> {
			double t = Math.clamp(1.0 - distance / r, 0.0, 1.0);
			return t * t * (3 - 2 * t);
		}));
	}

	/** @param coverage how opaque a pixel is, by its distance from the middle */
	private static Identifier paint(String name, int radius, DoubleUnaryOperator coverage) {
		int size = size(radius);
		NativeImage image = new NativeImage(size, size, false);

		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				double distance = Math.hypot(fromMiddle(x, radius), fromMiddle(y, radius));
				image.setPixel(x, y, white(coverage.applyAsDouble(distance)));
			}
		}

		Identifier id = Bloodlust.id("dynamic/" + name);
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "Bloodlust " + name, image));
		return id;
	}

	/** The pixel in the middle counts as no distance at all, so straight edges are as crisp as they can be. */
	private static double fromMiddle(int pixel, int radius) {
		return pixel == radius ? 0 : Math.abs(pixel - radius) - 0.5;
	}

	private static int white(double coverage) {
		return (int) Math.round(Math.clamp(coverage, 0.0, 1.0) * 255) << 24 | 0xFFFFFF;
	}
}
