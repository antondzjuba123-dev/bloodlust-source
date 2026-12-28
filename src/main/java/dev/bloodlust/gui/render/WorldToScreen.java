package dev.bloodlust.gui.render;

import java.util.Optional;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

/** Finds the spot on the screen where a point in the world was drawn in this frame. */
public final class WorldToScreen {
	private static final float CLOSEST = 0.05F;

	private static final Matrix4f TRANSFORM = new Matrix4f();
	private static Vec3 camera = Vec3.ZERO;

	private WorldToScreen() {
	}

	/** Called right before the world is drawn, with the matrices the game uses for it. */
	public static void remember(Vec3 position, Matrix4fc view, Matrix4fc projection) {
		projection.mul(view, TRANSFORM);
		camera = position;
	}

	/** Position as a share of the screen: (0, 0) is the top left corner, (1, 1) the bottom right. Empty if behind you. */
	public static Optional<Vec2> locate(Vec3 point) {
		Vec3 offset = point.subtract(camera);
		Vector4f result = TRANSFORM.transform(new Vector4f((float) offset.x, (float) offset.y, (float) offset.z, 1));

		if (result.w < CLOSEST) {
			return Optional.empty();
		}

		return Optional.of(new Vec2((result.x / result.w + 1) / 2, (1 - result.y / result.w) / 2));
	}
}
