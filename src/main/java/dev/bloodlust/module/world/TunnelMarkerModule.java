package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.WorldShapes;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.Objects;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the outline of a straight tunnel in front of you, in whichever of the four directions you face. Dig inside it to
 * keep a strip mine or a tunnel straight.
 */
public final class TunnelMarkerModule extends Module {
	private static final int RGB = 0xFFD042;
	private static final int LINE_ALPHA = 0xFF000000;
	private static final int FILL_ALPHA = 0x14000000;
	private static final int BLOCKS_BETWEEN_RINGS = 4;
	private static final long NOTHING = Long.MIN_VALUE;

	public final NumberSetting length = add(new NumberSetting("length", "Length", 16, 4, 64, 4, " blocks"));
	public final NumberSetting width = add(new NumberSetting("width", "Width", 1, 1, 5, 1, " blocks"));
	public final NumberSetting height = add(new NumberSetting("height", "Height", 2, 1, 5, 1, " blocks"));
	public final BooleanSetting throughWalls = add(new BooleanSetting("through_walls", "Show through walls", true));

	private final WorldShapes shapes = new WorldShapes();
	private long builtFor = NOTHING;

	public TunnelMarkerModule() {
		super("tunnel_marker", "Tunnel Marker", "Draws a guide for a straight tunnel", Category.WORLD, Icon.ROUTE);
		alsoKnownAs("StripMine", "TunnelGuide");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		BlockPos feet = player.blockPosition();
		Direction facing = player.getDirection();
		long state = Objects.hash(feet, facing, length.get(), width.get(), height.get());

		// The outline only moves when you step to another block or turn to another side.
		if (state != builtFor) {
			builtFor = state;
			build(feet, facing);
		}
	}

	private void build(BlockPos feet, Direction facing) {
		shapes.clear();
		int ahead = length.get().intValue();
		int across = width.get().intValue();
		int up = height.get().intValue();
		Direction right = facing.getClockWise();
		// A tunnel of even width has one more block on the right than on the left.
		BlockPos near = feet.relative(facing).relative(right.getOpposite(), (across - 1) / 2);
		BlockPos far = feet.relative(facing, ahead).relative(right, across / 2);
		AABB bounds = new AABB(
				Math.min(near.getX(), far.getX()), feet.getY(), Math.min(near.getZ(), far.getZ()),
				Math.max(near.getX(), far.getX()) + 1, feet.getY() + up, Math.max(near.getZ(), far.getZ()) + 1);
		shapes.box(bounds, GizmoStyle.strokeAndFill(LINE_ALPHA | RGB, 2, FILL_ALPHA | RGB));

		// Rings across the tunnel, so that the distance can be counted.
		for (int step = BLOCKS_BETWEEN_RINGS; step < ahead; step += BLOCKS_BETWEEN_RINGS) {
			BlockPos first = feet.relative(facing, step).relative(right.getOpposite(), (across - 1) / 2);
			BlockPos last = feet.relative(facing, step).relative(right, across / 2);
			boolean alongX = facing.getAxis() == Direction.Axis.X;
			// The ring lies in the middle of its block, where it can be told apart from the box around it.
			double along = (alongX ? first.getX() : first.getZ()) + 0.5;
			double sideMin = alongX ? Math.min(first.getZ(), last.getZ()) : Math.min(first.getX(), last.getX());
			double sideMax = (alongX ? Math.max(first.getZ(), last.getZ()) : Math.max(first.getX(), last.getX())) + 1;
			Vec3 a = alongX ? new Vec3(along, feet.getY(), sideMin) : new Vec3(sideMin, feet.getY(), along);
			Vec3 b = alongX ? new Vec3(along, feet.getY(), sideMax) : new Vec3(sideMax, feet.getY(), along);
			Vec3 lift = new Vec3(0, up, 0);
			shapes.line(a, b, LINE_ALPHA | RGB, 1);
			shapes.line(b, b.add(lift), LINE_ALPHA | RGB, 1);
			shapes.line(b.add(lift), a.add(lift), LINE_ALPHA | RGB, 1);
			shapes.line(a.add(lift), a, LINE_ALPHA | RGB, 1);
		}
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		shapes.draw(camera, throughWalls.get());
	}

	@Override
	protected void onDeactivate() {
		shapes.clear();
		builtFor = NOTHING;
	}

	@Override
	protected void onWorldLeft() {
		onDeactivate();
	}
}
