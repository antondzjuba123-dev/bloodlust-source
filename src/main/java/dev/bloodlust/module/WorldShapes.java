package dev.bloodlust.module;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.CuboidGizmo;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.RectGizmo;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Boxes, faces and lines that stay the same for many frames, such as the marks of a module that searches the world. The
 * game wants every shape handed over again for each frame, as a new object with new corner points, which adds up when
 * there are thousands. These are put together once, when something changed, and handed over as one shape. Groups of
 * them that are behind the camera are left out.
 */
public final class WorldShapes implements Gizmo {
	private final List<Group> groups = new ArrayList<>();
	private final List<Quad> quads = new ArrayList<>();
	private final List<Line> lines = new ArrayList<>();
	private final GizmoPrimitives recorder = new Recorder();
	private Vec3 eye = Vec3.ZERO;
	private Vec3 ahead = Vec3.ZERO;

	public void clear() {
		groups.clear();
		quads.clear();
		lines.clear();
	}

	/** Starts a group. Everything added until the next one lies within {@code radius} of {@code center}. */
	public void group(Vec3 center, double radius) {
		groups.add(new Group(center, radius, quads.size(), lines.size()));
	}

	/** Starts a group for everything inside this box. */
	public void group(AABB around) {
		double x = around.getXsize();
		double y = around.getYsize();
		double z = around.getZsize();
		group(around.getCenter(), Math.sqrt(x * x + y * y + z * z) / 2);
	}

	public void box(AABB box, GizmoStyle style) {
		new CuboidGizmo(box, style, false).emit(recorder, 1);
	}

	/** One side of the box between two corners. */
	public void face(Vec3 from, Vec3 to, Direction side, GizmoStyle style) {
		RectGizmo.fromCuboidFace(from, to, side, style).emit(recorder, 1);
	}

	public void line(Vec3 from, Vec3 to, int color, float width) {
		recorder.addLine(from, to, color, width);
	}

	/** Hands everything to the game for this frame. Call it every frame, just like the game's own gizmos. */
	public void draw(Camera camera, boolean throughWalls) {
		if (quads.isEmpty() && lines.isEmpty()) {
			return;
		}

		eye = camera.position();
		ahead = new Vec3(camera.forwardVector());
		GizmoProperties properties = Gizmos.addGizmo(this);

		if (throughWalls) {
			properties.setAlwaysOnTop();
		}
	}

	/** Called by the game later in the same frame. */
	@Override
	public void emit(GizmoPrimitives out, float alpha) {
		for (int i = 0; i < groups.size(); i++) {
			Group group = groups.get(i);
			double inFront = (group.center.x - eye.x) * ahead.x + (group.center.y - eye.y) * ahead.y
					+ (group.center.z - eye.z) * ahead.z;

			if (inFront < -group.radius) {
				continue;
			}

			boolean last = i + 1 == groups.size();
			int quadEnd = last ? quads.size() : groups.get(i + 1).firstQuad;
			int lineEnd = last ? lines.size() : groups.get(i + 1).firstLine;

			for (int q = group.firstQuad; q < quadEnd; q++) {
				Quad quad = quads.get(q);
				out.addQuad(quad.a, quad.b, quad.c, quad.d, fade(quad.color, alpha));
			}

			for (int l = group.firstLine; l < lineEnd; l++) {
				Line line = lines.get(l);
				out.addLine(line.from, line.to, fade(line.color, alpha), line.width);
			}
		}
	}

	private static int fade(int color, float alpha) {
		return alpha == 1 ? color : ARGB.multiplyAlpha(color, alpha);
	}

	/** Shapes added before the first group are never left out. */
	private void startGroupIfNeeded() {
		if (groups.isEmpty()) {
			group(Vec3.ZERO, Double.POSITIVE_INFINITY);
		}
	}

	/** Takes what the game's own boxes and faces are made of. */
	private final class Recorder implements GizmoPrimitives {
		@Override
		public void addQuad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
			startGroupIfNeeded();
			quads.add(new Quad(a, b, c, d, color));
		}

		@Override
		public void addLine(Vec3 from, Vec3 to, int color, float width) {
			startGroupIfNeeded();
			lines.add(new Line(from, to, color, width));
		}

		// Boxes and faces are made without these.

		@Override
		public void addPoint(Vec3 position, int color, float size) {
		}

		@Override
		public void addTriangleFan(Vec3[] points, int color) {
		}

		@Override
		public void addText(Vec3 position, String text, TextGizmo.Style style) {
		}
	}

	private record Group(Vec3 center, double radius, int firstQuad, int firstLine) {
	}

	private record Quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
	}

	private record Line(Vec3 from, Vec3 to, int color, float width) {
	}
}
