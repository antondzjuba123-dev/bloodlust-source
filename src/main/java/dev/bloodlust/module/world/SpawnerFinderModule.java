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
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Marks mob spawners through walls, and says which mob each one makes when the game tells us. */
public final class SpawnerFinderModule extends Module {
	private static final float LINE_WIDTH = 2;
	private static final int LINE_ALPHA = 0xFF000000;
	private static final int FILL_ALPHA = 0x30000000;
	private static final int TICKS_BETWEEN_SCANS = 4;
	/** Drawing more than this many boxes costs too many frames. The closest ones win. */
	private static final int MAX_SHOWN = 200;
	/** Names are only written above the closest few, so the screen does not fill up with text. */
	private static final int MAX_LABELS = 12;
	private static final int SPAWNER = 0xFF6B81;
	private static final int TRIAL_SPAWNER = 0xFFB454;
	private static final int VAULT = 0x5CE9E4;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 64, 16, 128, 8, " blocks"));
	public final BooleanSetting names = add(new BooleanSetting("names", "Show mob names", true));
	public final BooleanSetting trialSpawners = add(new BooleanSetting("trial_spawners", "Include trial spawners", false));
	public final BooleanSetting vaults = add(new BooleanSetting("vaults", "Include vaults", false));

	private final WorldShapes shapes = new WorldShapes();
	private List<Mark> shown = List.of();
	private int untilNextScan;

	public SpawnerFinderModule() {
		super("spawner_finder", "Spawner Finder", "See mob spawners through walls", Category.WORLD, Icon.SKULL);
		alsoKnownAs("SpawnerESP", "DungeonFinder");
	}

	/** How many are being shown. */
	public int found() {
		return isActive() ? shown.size() : 0;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (untilNextScan-- > 0) {
			return;
		}

		untilNextScan = TICKS_BETWEEN_SCANS - 1;
		List<Mark> found = new ArrayList<>();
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

		Vec3 here = player.position();
		found.sort(Comparator.comparingDouble(mark -> mark.bounds.getCenter().distanceToSqr(here)));
		List<Mark> nearest = found.size() > MAX_SHOWN ? found.subList(0, MAX_SHOWN) : found;

		// Nothing changed in most scans, and then the boxes are not put together again.
		if (!nearest.equals(shown)) {
			shown = List.copyOf(nearest);
			shapes.clear();

			for (Mark mark : shown) {
				shapes.group(mark.bounds);
				shapes.box(mark.bounds,
						GizmoStyle.strokeAndFill(LINE_ALPHA | mark.rgb, LINE_WIDTH, FILL_ALPHA | mark.rgb));
			}
		}
	}

	private void addIfWanted(List<Mark> found, LocalPlayer player, BlockEntity block) {
		int rgb;
		String label;

		switch (block) {
			case SpawnerBlockEntity spawner -> {
				rgb = SPAWNER;
				label = spawnerName(player.level(), spawner);
			}
			case TrialSpawnerBlockEntity spawner when trialSpawners.get() -> {
				rgb = TRIAL_SPAWNER;
				label = "Trial spawner";
			}
			case VaultBlockEntity vault when vaults.get() -> {
				rgb = VAULT;
				label = "Vault";
			}
			default -> {
				return;
			}
		}

		BlockPos pos = block.getBlockPos();

		if (pos.distToCenterSqr(player.position()) > range.get() * range.get()) {
			return;
		}

		VoxelShape shape = block.getBlockState().getShape(player.level(), pos);
		AABB bounds = shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
		found.add(new Mark(bounds, rgb, label));
	}

	/** "Zombie spawner", or just "Spawner" while the game has not told us which mob it makes. */
	private static String spawnerName(Level level, SpawnerBlockEntity spawner) {
		Entity mob = spawner.getSpawner().getOrCreateDisplayEntity(level, spawner.getBlockPos());
		return mob == null ? "Spawner" : mob.getType().getDescription().getString() + " spawner";
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		shapes.draw(camera, true);

		if (!names.get()) {
			return;
		}

		for (int i = 0; i < Math.min(shown.size(), MAX_LABELS); i++) {
			Mark mark = shown.get(i);
			Vec3 above = mark.bounds.getCenter().add(0, mark.bounds.getYsize() / 2 + 0.5, 0);
			GizmoProperties label = Gizmos.billboardText(mark.label, above,
					TextGizmo.Style.forColorAndCentered(LINE_ALPHA | mark.rgb));
			label.setAlwaysOnTop();
		}
	}

	@Override
	protected void onDeactivate() {
		shown = List.of();
		untilNextScan = 0;
		shapes.clear();
	}

	@Override
	protected void onWorldLeft() {
		onDeactivate();
	}

	private record Mark(AABB bounds, int rgb, String label) {
	}
}
