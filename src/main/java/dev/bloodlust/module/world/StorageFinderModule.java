package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.WorldShapes;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Draws a box around chests and similar blocks, visible through walls. */
public final class StorageFinderModule extends Module {
	private static final float LINE_WIDTH = 2;
	private static final int LINE_ALPHA = 0xFF000000;
	private static final int FILL_ALPHA = 0x30000000;
	private static final int TICKS_BETWEEN_SCANS = 2;
	/** Drawing more than this many boxes costs too many frames. The closest ones win. */
	private static final int MAX_SHOWN = 500;

	public final MultiSetting<StorageKind> kinds = add(new MultiSetting<>("kinds", "Show", StorageKind.class,
			EnumSet.of(StorageKind.CHESTS, StorageKind.BARRELS, StorageKind.SHULKERS)));
	public final NumberSetting range = add(new NumberSetting("range", "Range", 64, 16, 128, 8, " blocks"));

	private final WorldShapes shapes = new WorldShapes();
	private List<Box> shown = List.of();
	private int count;
	private int untilNextScan;

	public StorageFinderModule() {
		super("storage_finder", "Storage Finder", "See chests through walls", Category.WORLD, Icon.PACKAGE);
		alsoKnownAs("ChestESP", "StorageESP", "BedESP");
	}

	/** How many blocks are being shown. */
	public int found() {
		return isActive() ? count : 0;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (untilNextScan-- > 0) {
			return;
		}

		untilNextScan = TICKS_BETWEEN_SCANS - 1;
		List<Box> found = new ArrayList<>();
		double reach = range.get();
		int minX = SectionPos.blockToSectionCoord(player.getX() - reach);
		int maxX = SectionPos.blockToSectionCoord(player.getX() + reach);
		int minZ = SectionPos.blockToSectionCoord(player.getZ() - reach);
		int maxZ = SectionPos.blockToSectionCoord(player.getZ() + reach);

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				LevelChunk chunk = player.level().getChunkSource().getChunkNow(x, z);

				if (chunk != null) {
					chunk.getBlockEntities().values().forEach(block -> addIfWanted(found, player, block));
				}
			}
		}

		count = found.size();

		List<Box> nearest = found;

		if (found.size() > MAX_SHOWN) {
			Vec3 here = player.position();
			found.sort(Comparator.comparingDouble(box -> box.bounds.getCenter().distanceToSqr(here)));
			nearest = found.subList(0, MAX_SHOWN);
		}

		// Nothing changed in most ticks, and then the boxes are not put together again.
		if (!nearest.equals(shown)) {
			shown = List.copyOf(nearest);
			shapes.clear();

			for (Box box : shown) {
				shapes.group(box.bounds);
				shapes.box(box.bounds, GizmoStyle.strokeAndFill(LINE_ALPHA | box.rgb, LINE_WIDTH, FILL_ALPHA | box.rgb));
			}
		}
	}

	private void addIfWanted(List<Box> found, LocalPlayer player, BlockEntity block) {
		StorageKind kind = StorageKind.of(block);
		BlockPos pos = block.getBlockPos();

		if (kind == null || !kinds.isSelected(kind)
				|| pos.distToCenterSqr(player.position()) > range.get() * range.get()) {
			return;
		}

		VoxelShape shape = block.getBlockState().getShape(player.level(), pos);
		AABB bounds = shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
		found.add(new Box(bounds, kind.rgb()));
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		shapes.draw(camera, true);
	}

	@Override
	protected void onDeactivate() {
		shown = List.of();
		count = 0;
		untilNextScan = 0;
		shapes.clear();
	}

	private record Box(AABB bounds, int rgb) {
	}
}
