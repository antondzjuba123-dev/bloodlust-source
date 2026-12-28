package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.WorldShapes;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;

/**
 * Marks the ground where hostile mobs can spawn: red at any time, yellow only at night. Touching spots of one colour are
 * drawn as one patch.
 */
public final class LightLevelsModule extends Module {
	private static final int HEIGHT = 8;
	private static final int TICKS_BETWEEN_SCANS = 5;
	private static final int MAX_SPOTS = 3000;
	private static final int ALWAYS = 0xFF6B81;
	private static final int AT_NIGHT = 0xFFD454;
	private static final int FILL_ALPHA = 0x50000000;
	private static final int LINE_ALPHA = 0xC0000000;
	private static final float LINE_WIDTH = 1.5F;
	private static final double INSET = 0.12;
	/** Just above the block, so the mark and the ground don't flicker through each other. */
	private static final double LIFT = 0.015;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 16, 8, 24, 4, " blocks"));
	public final BooleanSetting night = add(new BooleanSetting("night", "Mark night spots too", true));

	private final AreaScan<Spot> scan = new AreaScan<>(TICKS_BETWEEN_SCANS, MAX_SPOTS);
	private final WorldShapes shapes = new WorldShapes();

	public LightLevelsModule() {
		super("light_levels", "Light Levels", "Shows where mobs spawn", Category.WORLD, Icon.LIGHTBULB);
	}

	/** How many places are marked red. */
	public long dangerousSpots() {
		return isActive() ? scan.result().stream().filter(spot -> spot.rgb == ALWAYS).count() : 0;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (scan.tick(player.level(), player.blockPosition(), (int) Math.round(range.get()), HEIGHT, this::check)) {
			mark(scan.result());
		}
	}

	private void check(Level level, BlockPos pos, List<Spot> found) {
		DimensionType dimension = level.dimensionType();
		int darkEnough = dimension.monsterSpawnLightTest().getMaxValue();
		int blockLimit = Math.min(darkEnough, dimension.monsterSpawnBlockLightLimit());

		// Cheapest question first: most of these blocks are solid or lit.
		if (level.getBlockState(pos).isSolidRender()
				|| level.getBrightness(LightLayer.BLOCK, pos) > blockLimit
				|| !SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(level, pos, EntityType.ZOMBIE)) {
			return;
		}

		boolean always = level.getBrightness(LightLayer.SKY, pos) <= darkEnough;

		if (always || night.get()) {
			found.add(new Spot(pos.immutable(), always ? ALWAYS : AT_NIGHT));
		}
	}

	/** Joins the spots into rows along x, then rows of the same length into patches along z, and draws those. */
	private void mark(List<Spot> spots) {
		List<Spot> sorted = new ArrayList<>(spots);
		sorted.sort(Comparator.comparingInt(Spot::rgb).thenComparingInt(spot -> spot.pos.getY())
				.thenComparingInt(spot -> spot.pos.getZ()).thenComparingInt(spot -> spot.pos.getX()));
		List<Patch> rows = new ArrayList<>();

		for (Spot spot : sorted) {
			Patch last = rows.isEmpty() ? null : rows.getLast();
			BlockPos pos = spot.pos;

			if (last != null && last.rgb == spot.rgb && last.y == pos.getY() && last.minZ == pos.getZ()
					&& last.maxX + 1 == pos.getX()) {
				rows.set(rows.size() - 1, last.toX(pos.getX()));
			} else {
				rows.add(new Patch(spot.rgb, pos.getY(), pos.getX(), pos.getX(), pos.getZ(), pos.getZ()));
			}
		}

		rows.sort(Comparator.comparingInt(Patch::rgb).thenComparingInt(Patch::y).thenComparingInt(Patch::minX)
				.thenComparingInt(Patch::maxX).thenComparingInt(Patch::minZ));
		List<Patch> patches = new ArrayList<>();

		for (Patch row : rows) {
			Patch last = patches.isEmpty() ? null : patches.getLast();

			if (last != null && last.rgb == row.rgb && last.y == row.y && last.minX == row.minX && last.maxX == row.maxX
					&& last.maxZ + 1 == row.minZ) {
				patches.set(patches.size() - 1, last.toZ(row.minZ));
			} else {
				patches.add(row);
			}
		}

		shapes.clear();

		for (Patch patch : patches) {
			Vec3 from = new Vec3(patch.minX + INSET, patch.y + LIFT, patch.minZ + INSET);
			Vec3 to = new Vec3(patch.maxX + 1 - INSET, patch.y + LIFT, patch.maxZ + 1 - INSET);
			shapes.group(from.add(to).scale(0.5), from.distanceTo(to) / 2);
			shapes.face(from, to, Direction.UP,
					GizmoStyle.strokeAndFill(LINE_ALPHA | patch.rgb, LINE_WIDTH, FILL_ALPHA | patch.rgb));
		}
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		shapes.draw(camera, false);
	}

	@Override
	protected void onDeactivate() {
		scan.reset();
		shapes.clear();
	}

	private record Spot(BlockPos pos, int rgb) {
	}

	/** Blocks from {@code minX} to {@code maxX} and {@code minZ} to {@code maxZ}, all included. */
	private record Patch(int rgb, int y, int minX, int maxX, int minZ, int maxZ) {
		Patch toX(int x) {
			return new Patch(rgb, y, minX, x, minZ, maxZ);
		}

		Patch toZ(int z) {
			return new Patch(rgb, y, minX, maxX, minZ, z);
		}
	}
}
