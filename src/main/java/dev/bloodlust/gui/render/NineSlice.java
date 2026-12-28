package dev.bloodlust.gui.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

/**
 * A rectangle with a round texture from {@link ShapeTextures} in its corners. The game compares every element on the
 * screen with the ones below it, so a shape that is made of many of them slows down everything else. This is only one.
 *
 * @param corner size of the corners, in the same pixels as the rectangle
 * @param colors at the left edge, at both ends of the straight part, and at the right edge
 */
record NineSlice(TextureSetup textureSetup, Matrix3x2f pose, int left, int top, int right, int bottom, int corner,
		int[] colors, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds)
		implements GuiElementRenderState {
	static NineSlice of(TextureSetup texture, Matrix3x2f pose, int left, int top, int right, int bottom, int corner,
			int[] colors, @Nullable ScreenRectangle scissor) {
		ScreenRectangle whole = new ScreenRectangle(left, top, right - left, bottom - top).transformMaxBounds(pose);
		return new NineSlice(texture, pose, left, top, right, bottom, corner, colors, scissor,
				scissor == null ? whole : scissor.intersection(whole));
	}

	@Override
	public RenderPipeline pipeline() {
		return RenderPipelines.GUI_TEXTURED;
	}

	@Override
	public void buildVertices(VertexConsumer vertices) {
		for (int column = 0; column < 3; column++) {
			int x0 = position(left, right, column);
			int x1 = position(left, right, column + 1);

			for (int row = 0; row < 3 && x0 < x1; row++) {
				int y0 = position(top, bottom, row);
				int y1 = position(top, bottom, row + 1);

				if (y0 < y1) {
					float u0 = start(column);
					float u1 = end(column);
					float v0 = start(row);
					float v1 = end(row);
					vertices.addVertexWith2DPose(pose, x0, y0).setUv(u0, v0).setColor(colors[column]);
					vertices.addVertexWith2DPose(pose, x0, y1).setUv(u0, v1).setColor(colors[column]);
					vertices.addVertexWith2DPose(pose, x1, y1).setUv(u1, v1).setColor(colors[column + 1]);
					vertices.addVertexWith2DPose(pose, x1, y0).setUv(u1, v0).setColor(colors[column + 1]);
				}
			}
		}
	}

	/** The four places where a slice starts or ends. */
	private int position(int from, int to, int index) {
		return switch (index) {
			case 0 -> from;
			case 1 -> from + corner;
			case 2 -> to - corner;
			default -> to;
		};
	}

	/** Where a slice starts in the texture. The straight part repeats the single pixel in the middle of it. */
	private float start(int slice) {
		return switch (slice) {
			case 0 -> 0;
			case 1 -> 0.5F;
			default -> (corner + 1.0F) / ShapeTextures.size(corner);
		};
	}

	private float end(int slice) {
		return switch (slice) {
			case 0 -> (float) corner / ShapeTextures.size(corner);
			case 1 -> 0.5F;
			default -> 1;
		};
	}
}
