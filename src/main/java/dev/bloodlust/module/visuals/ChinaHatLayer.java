package dev.bloodlust.module.visuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Theme;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** The China Hat as a part of the player, so that it follows the head in every pose and shows in the inventory too. */
public final class ChinaHatLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	/** Plain white, because the colour comes from the theme. Drawn from both sides. */
	private static final RenderType MATERIAL = RenderTypes.entityTranslucent(Bloodlust.id("textures/entity/china_hat.png"));
	private static final int SLICES = 32;
	/** In blocks, measured from the neck. Up is negative in models. At this height even a helmet stays inside the cone. */
	private static final float BRIM = -0.455F;
	private static final float HEIGHT = 0.34F;
	private static final float RADIUS = 0.68F;
	/** The solid edge starts this far from the tip, as a share of the slope. */
	private static final float EDGE = 0.95F;

	public ChinaHatLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
		super(renderer);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
		ChinaHatModule module = Bloodlust.modules().chinaHat;

		if (state.isInvisible || !module.isWornBy(state.id)) {
			return;
		}

		float fill = module.fill.get().floatValue() / 100;
		pose.pushPose();
		getParentModel().root().translateAndRotate(pose);
		getParentModel().translateToHead(pose);
		collector.submitCustomGeometry(pose, MATERIAL, (at, vertices) -> draw(at, vertices, light, fill));
		pose.popPose();
	}

	private static void draw(PoseStack.Pose pose, VertexConsumer vertices, int light, float fill) {
		for (int i = 0; i < SLICES; i++) {
			// There and back again, so that the two ends of the gradient meet.
			int from = Theme.accent(Math.abs(2F * i / SLICES - 1));
			int to = Theme.accent(Math.abs(2F * (i + 1) / SLICES - 1));
			band(pose, vertices, light, i, 0, EDGE, Theme.fade(from, fill), Theme.fade(to, fill));
			band(pose, vertices, light, i, EDGE, 1, from, to);
		}
	}

	/** One slice of the cone, between two distances from the tip. */
	private static void band(PoseStack.Pose pose, VertexConsumer vertices, int light, int slice, float top, float bottom,
			int from, int to) {
		vertex(pose, vertices, light, slice, top, from);
		vertex(pose, vertices, light, slice, bottom, from);
		vertex(pose, vertices, light, slice + 1, bottom, to);
		vertex(pose, vertices, light, slice + 1, top, to);
	}

	private static void vertex(PoseStack.Pose pose, VertexConsumer vertices, int light, int slice, float down, int color) {
		double angle = 2 * Math.PI * slice / SLICES;
		float x = (float) Math.cos(angle);
		float z = (float) Math.sin(angle);
		float slope = (float) Math.hypot(HEIGHT, RADIUS);
		vertices.addVertex(pose, x * RADIUS * down, BRIM - HEIGHT * (1 - down), z * RADIUS * down)
				.setColor(color)
				.setUv(0.5F, 0.5F)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(pose, x * HEIGHT / slope, -RADIUS / slope, z * HEIGHT / slope);
	}
}
