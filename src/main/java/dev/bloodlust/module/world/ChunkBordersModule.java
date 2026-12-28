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
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Draws the edges of the chunks around you, and optionally the 16-block layers inside them. */
public final class ChunkBordersModule extends Module {
	private static final int SIZE = 16;
	private static final long NOTHING = Long.MIN_VALUE;
	private static final int ALPHA = 0xFF000000;
	private static final int YOUR_CHUNK = 0xFFD042;
	private static final int OTHER_CHUNKS = 0x5B82FF;
	private static final int LAYERS = 0x5CE9E4;

	public final BooleanSetting subChunks = add(new BooleanSetting("sub_chunks", "Show 16-block layers", true));
	public final NumberSetting range = add(new NumberSetting("range", "Range", 2, 1, 4, 1, " chunks"));
	public final NumberSetting height = add(new NumberSetting("height", "Height", 32, 16, 128, 16, " blocks"));

	private final WorldShapes shapes = new WorldShapes();
	private long builtFor = NOTHING;

	public ChunkBordersModule() {
		super("chunk_borders", "Chunk Borders", "Shows where chunks start and end", Category.WORLD, Icon.FENCE);
		alsoKnownAs("ChunkLines", "F3+G");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		int chunkX = SectionPos.blockToSectionCoord(player.getBlockX());
		int chunkZ = SectionPos.blockToSectionCoord(player.getBlockZ());
		int layer = SectionPos.blockToSectionCoord(player.getBlockY());
		long state = Objects.hash(chunkX, chunkZ, layer, subChunks.get(), range.get(), height.get(),
				player.level().dimension());

		// The lines only change when you cross into another chunk or layer, or change a setting.
		if (state != builtFor) {
			builtFor = state;
			build(player.level(), chunkX, chunkZ, player.getBlockY());
		}
	}

	private void build(Level level, int chunkX, int chunkZ, int y) {
		shapes.clear();
		int reach = range.get().intValue();
		double bottom = Math.max(level.getMinY(), Math.floorDiv((int) (y - height.get()), SIZE) * SIZE);
		double top = Math.min(level.getMaxY() + 1, (Math.floorDiv((int) (y + height.get()), SIZE) + 1) * SIZE);
		int west = (chunkX - reach) * SIZE;
		int east = (chunkX + reach + 1) * SIZE;
		int north = (chunkZ - reach) * SIZE;
		int south = (chunkZ + reach + 1) * SIZE;

		for (int x = chunkX - reach; x <= chunkX + reach + 1; x++) {
			for (int z = chunkZ - reach; z <= chunkZ + reach + 1; z++) {
				boolean yours = x >= chunkX && x <= chunkX + 1 && z >= chunkZ && z <= chunkZ + 1;
				shapes.line(new Vec3(x * SIZE, bottom, z * SIZE), new Vec3(x * SIZE, top, z * SIZE),
						ALPHA | (yours ? YOUR_CHUNK : OTHER_CHUNKS), yours ? 3 : 1.5F);
			}
		}

		if (!subChunks.get()) {
			return;
		}

		for (double layer = bottom; layer <= top; layer += SIZE) {
			for (int x = chunkX - reach; x <= chunkX + reach + 1; x++) {
				shapes.line(new Vec3(x * SIZE, layer, north), new Vec3(x * SIZE, layer, south), ALPHA | LAYERS, 1);
			}

			for (int z = chunkZ - reach; z <= chunkZ + reach + 1; z++) {
				shapes.line(new Vec3(west, layer, z * SIZE), new Vec3(east, layer, z * SIZE), ALPHA | LAYERS, 1);
			}
		}
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		shapes.draw(camera, false);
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
