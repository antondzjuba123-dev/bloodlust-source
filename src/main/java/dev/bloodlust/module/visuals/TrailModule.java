package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.WorldShapes;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws a line where you have been, so that you find your way back out of a cave. It survives your death. */
public final class TrailModule extends Module {
	private static final float LINE_WIDTH = 3;
	private static final double SPACING = 1;
	/** Nobody moves this far in one tick. Teleports and portals leave a gap in the line. */
	private static final double TELEPORT = 10;
	private static final double LIFT = 0.1;

	public final NumberSetting length = add(new NumberSetting("length", "Length", 500, 50, 2000, 50, " blocks"));
	public final BooleanSetting throughWalls = add(new BooleanSetting("through_walls", "Show through walls", false));

	/** Oldest first. */
	private final Deque<Point> points = new ArrayDeque<>();
	private @Nullable Level level;
	private final WorldShapes shapes = new WorldShapes();
	private int builtSize = -1;
	private @Nullable Point builtFirst;
	private @Nullable Point builtLast;
	private int builtStart;
	private int builtEnd;

	public TrailModule() {
		super("trail", "Trail", "Shows the way you came", Category.VISUALS, Icon.WAY_BACK);
		alsoKnownAs("Breadcrumbs", "BreadcrumbTrail");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (player.level() != level) {
			points.clear();
			level = player.level();
		}

		Vec3 here = player.position().add(0, LIFT, 0);
		double moved = points.isEmpty() ? Double.POSITIVE_INFINITY : points.getLast().position.distanceTo(here);

		if (moved >= SPACING) {
			points.addLast(new Point(here, moved < TELEPORT));
		}

		while (points.size() > length.get()) {
			points.removeFirst();
		}
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		int start = Theme.accent(0);
		int end = Theme.accent(1);

		// The line only changes when a point comes or goes, which is much less often than a frame.
		if (points.size() != builtSize || points.peekFirst() != builtFirst || points.peekLast() != builtLast
				|| start != builtStart || end != builtEnd) {
			build();
			builtSize = points.size();
			builtFirst = points.peekFirst();
			builtLast = points.peekLast();
			builtStart = start;
			builtEnd = end;
		}

		shapes.draw(camera, throughWalls.get());

		if (!points.isEmpty()) {
			draw(points.getLast().position, player.getPosition(partialTick).add(0, LIFT, 0), 1);
		}
	}

	private void build() {
		shapes.clear();
		Vec3 previous = null;
		int index = 0;

		for (Point point : points) {
			if (previous != null && point.joined) {
				shapes.group(previous.add(point.position).scale(0.5), previous.distanceTo(point.position) / 2 + 1);
				shapes.line(previous, point.position, Theme.accent((float) index / points.size()), LINE_WIDTH);
			}

			previous = point.position;
			index++;
		}
	}

	private void draw(Vec3 from, Vec3 to, float age) {
		GizmoProperties line = Gizmos.line(from, to, Theme.accent(age), LINE_WIDTH);

		if (throughWalls.get()) {
			line.setAlwaysOnTop();
		}
	}

	/** Also runs when the player dies. The trail is most useful after that, so only switching it off clears it. */
	@Override
	protected void onDeactivate() {
		if (!isEnabled()) {
			points.clear();
		}
	}

	@Override
	protected void onWorldLeft() {
		points.clear();
		level = null;
	}

	/** @param joined whether the player walked here from the point before */
	private record Point(Vec3 position, boolean joined) {
	}
}
