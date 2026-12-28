package dev.bloodlust.module.visuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** The crown, halo and horns of supporters, built out of small boxes like everything else in the game. */
public final class HeadpieceLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	/** Plain white, because every box has its own colour. */
	private static final RenderType MATERIAL = RenderTypes.entityTranslucent(Bloodlust.id("textures/entity/china_hat.png"));
	/** The game's models are measured in sixteenths of a block. */
	private static final float UNIT = 1 / 16F;

	private static final int GOLD = 0xFFF2C14E;
	private static final int DARK_GOLD = 0xFFC48A2C;
	private static final int RUBY = 0xFFD1394A;
	private static final int LIGHT = 0xFFFFE9A8;
	private static final int HORN = 0xFF3A3238;
	private static final int HORN_MIDDLE = 0xFF6B2A35;
	private static final int HORN_TIP = 0xFFD1394A;

	public HeadpieceLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
		super(renderer);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
		if (state.isInvisible || Bloodlust.modules().chinaHat.isWornBy(state.id)) {
			return;
		}

		Headpiece headpiece = Bloodlust.modules().supporterCosmetics.headpieceOf(state.id);

		if (headpiece == Headpiece.NOTHING) {
			return;
		}

		pose.pushPose();
		getParentModel().root().translateAndRotate(pose);
		getParentModel().translateToHead(pose);

		if (headpiece == Headpiece.HALO) {
			pose.translate(0, (float) Math.sin(state.ageInTicks * 0.08F) * 0.3F * UNIT, 0);
		}

		collector.submitCustomGeometry(pose, MATERIAL, (at, vertices) -> {
			switch (headpiece) {
				case CROWN -> drawCrown(new Boxes(at, vertices, light));
				case HALO -> drawHalo(new Boxes(at, vertices, LightTexture.FULL_BRIGHT));
				case HORNS -> drawHorns(new Boxes(at, vertices, light));
				case NOTHING -> {
				}
			}
		});
		pose.popPose();
	}

	/** Sits around the head, wide enough for a helmet. The head itself goes from -4 to 4 and up to -8, because up is negative. */
	private static void drawCrown(Boxes boxes) {
		for (int side = -1; side <= 1; side += 2) {
			boxes.add(-5.6F, -8.4F, side * 5.3F - 0.3F, 5.6F, -6.4F, side * 5.3F + 0.3F, GOLD);
			boxes.add(side * 5.3F - 0.3F, -8.4F, -5, side * 5.3F + 0.3F, -6.4F, 5, GOLD);
			boxes.add(-0.7F, -8, side * 5.7F - 0.2F, 0.7F, -6.8F, side * 5.7F + 0.2F, RUBY);
			boxes.add(side * 5.7F - 0.2F, -8, -0.7F, side * 5.7F + 0.2F, -6.8F, 0.7F, RUBY);

			for (int step = -1; step <= 1; step++) {
				float top = step == 0 ? -10.6F : -10;
				boxes.add(step * 4.8F - 0.8F, top, side * 5.3F - 0.3F, step * 4.8F + 0.8F, -8.4F, side * 5.3F + 0.3F, DARK_GOLD);
			}

			boxes.add(side * 5.3F - 0.3F, -10.6F, -0.8F, side * 5.3F + 0.3F, -8.4F, 0.8F, DARK_GOLD);
		}
	}

	private static void drawHalo(Boxes boxes) {
		for (int side = -1; side <= 1; side += 2) {
			boxes.add(-3, -12.6F, side * 4.5F - 0.5F, 3, -11.6F, side * 4.5F + 0.5F, LIGHT);
			boxes.add(side * 4.5F - 0.5F, -12.6F, -3, side * 4.5F + 0.5F, -11.6F, 3, LIGHT);

			for (int corner = -1; corner <= 1; corner += 2) {
				boxes.add(side * 3.5F - 0.5F, -12.6F, corner * 3.5F - 0.5F, side * 3.5F + 0.5F, -11.6F, corner * 3.5F + 0.5F, LIGHT);
			}
		}
	}

	/** From the sides of the forehead outwards, then up. The face is at the negative end of z. */
	private static void drawHorns(Boxes boxes) {
		for (int side = -1; side <= 1; side += 2) {
			boxes.add(side * 5.2F - 1.2F, -8.2F, -3.2F, side * 5.2F + 1.2F, -5.8F, -0.8F, HORN);
			boxes.add(side * 7 - 0.9F, -10.4F, -2.9F, side * 7 + 0.9F, -7, -1.1F, HORN_MIDDLE);
			boxes.add(side * 7.2F - 0.5F, -12.4F, -2.5F, side * 7.2F + 0.5F, -10.4F, -1.5F, HORN_TIP);
		}
	}

	/** Draws boxes given by two corners. */
	private record Boxes(PoseStack.Pose pose, VertexConsumer vertices, int light) {
		void add(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
			side(0, -1, 0, color, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
			side(0, 1, 0, color, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1);
			side(0, 0, -1, color, x1, y2, z1, x2, y2, z1, x2, y1, z1, x1, y1, z1);
			side(0, 0, 1, color, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
			side(-1, 0, 0, color, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
			side(1, 0, 0, color, x2, y2, z1, x2, y2, z2, x2, y1, z2, x2, y1, z1);
		}

		private void side(float nx, float ny, float nz, int color, float... corners) {
			for (int i = 0; i < corners.length; i += 3) {
				vertices.addVertex(pose, corners[i] * UNIT, corners[i + 1] * UNIT, corners[i + 2] * UNIT)
						.setColor(color)
						.setUv(0.5F, 0.5F)
						.setOverlay(OverlayTexture.NO_OVERLAY)
						.setLight(light)
						.setNormal(pose, nx, ny, nz);
			}
		}
	}
}
