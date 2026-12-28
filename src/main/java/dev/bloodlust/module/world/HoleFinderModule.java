package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.WorldShapes;
import dev.bloodlust.setting.NumberSetting;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Marks holes where no explosion can reach you: green if they are all bedrock, yellow with obsidian in them. */
public final class HoleFinderModule extends Module {
	private static final int HEIGHT = 5;
	private static final int TICKS_BETWEEN_SCANS = 5;
	private static final int MAX_HOLES = 1000;
	private static final int BEDROCK = 0x7BE495;
	private static final int OBSIDIAN = 0xFFB454;
	private static final int LINE_ALPHA = 0xD0000000;
	private static final int FILL_ALPHA = 0x40000000;
	private static final double THICKNESS = 0.1;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 10, 4, 20, 2, " blocks"));

	private final AreaScan<Hole> scan = new AreaScan<>(TICKS_BETWEEN_SCANS, MAX_HOLES);
	private final WorldShapes shapes = new WorldShapes();

	public HoleFinderModule() {
		super("hole_finder", "Hole Finder", "Shows blast-proof holes", Category.WORLD, Icon.HOLE);
		alsoKnownAs("HoleESP");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (scan.tick(player.level(), player.blockPosition(), range.get().intValue(), HEIGHT, HoleFinderModule::check)) {
			shapes.clear();

			for (Hole hole : scan.result()) {
				shapes.group(hole.bounds);
				shapes.box(hole.bounds, GizmoStyle.strokeAndFill(LINE_ALPHA | hole.rgb, 2, FILL_ALPHA | hole.rgb));
			}
		}
	}

	private static void check(Level level, BlockPos pos, List<Hole> found) {
		int rgb = colorOf(level, pos);

		if (rgb != 0) {
			found.add(new Hole(new AABB(pos).setMaxY(pos.getY() + THICKNESS), rgb));
		}
	}

	/** 0 if there is no safe hole here. */
	private static int colorOf(Level level, BlockPos pos) {
		if (!level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above()) || !level.isEmptyBlock(pos.above(2))) {
			return 0;
		}

		boolean onlyBedrock = true;

		for (Direction side : Direction.values()) {
			if (side == Direction.UP) {
				continue;
			}

			BlockPos wall = pos.relative(side);
			Block block = level.getBlockState(wall).getBlock();

			if (!BlockPlacer.isBlastProof(block) || level.getBlockState(wall).getCollisionShape(level, wall).isEmpty()) {
				return 0;
			}

			onlyBedrock &= block == Blocks.BEDROCK;
		}

		return onlyBedrock ? BEDROCK : OBSIDIAN;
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

	private record Hole(AABB bounds, int rgb) {
	}
}
