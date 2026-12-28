package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.WorldShapes;
import dev.bloodlust.setting.NumberSetting;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Marks the chunks where slimes can spawn. The game never tells a player the world seed, so this only works in a world
 * you play alone. On a server nothing is shown.
 */
public final class SlimeChunksModule extends Module {
	private static final int SIZE = 16;
	private static final int GREEN = 0x7BE495;
	private static final int LINE_ALPHA = 0xFF000000;
	private static final int FILL_ALPHA = 0x20000000;
	private static final long NO_CHUNK = Long.MIN_VALUE;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 3, 1, 8, 1, " chunks"));
	public final NumberSetting height = add(new NumberSetting("height", "Height", 16, 8, 64, 8, " blocks"));

	private final WorldShapes shapes = new WorldShapes();
	private final Map<Long, Boolean> known = new HashMap<>();
	private long seed;
	private boolean hasSeed;
	private long builtFor = NO_CHUNK;

	public SlimeChunksModule() {
		super("slime_chunks", "Slime Chunks", "Shows where slimes spawn (singleplayer only)", Category.WORLD,
				Icon.DROPLETS);
		alsoKnownAs("SlimeFinder");
	}

	/** False on a server, and in the Nether and the End, where the seed is not known or does not matter. */
	public boolean available() {
		return isActive() && hasSeed;
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		forget();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		boolean overworld = player.level().dimension() == Level.OVERWORLD;

		if (server == null || !overworld) {
			if (hasSeed || builtFor != NO_CHUNK) {
				forget();
			}

			return;
		}

		long worldSeed = server.overworld().getSeed();

		if (!hasSeed || worldSeed != seed) {
			forget();
			seed = worldSeed;
			hasSeed = true;
		}

		int chunkX = SectionPos.blockToSectionCoord(player.getBlockX());
		int chunkZ = SectionPos.blockToSectionCoord(player.getBlockZ());
		long state = Objects.hash(chunkX, chunkZ, player.getBlockY(), range.get(), height.get());

		if (state != builtFor) {
			builtFor = state;
			build(chunkX, chunkZ, player.getBlockY());
		}
	}

	private void build(int chunkX, int chunkZ, int y) {
		shapes.clear();
		int reach = range.get().intValue();
		double bottom = y - height.get();
		double top = y + height.get();

		for (int x = chunkX - reach; x <= chunkX + reach; x++) {
			for (int z = chunkZ - reach; z <= chunkZ + reach; z++) {
				if (isSlimeChunk(x, z)) {
					AABB bounds = new AABB(x * SIZE, bottom, z * SIZE, (x + 1) * SIZE, top, (z + 1) * SIZE);
					shapes.group(bounds);
					shapes.box(bounds, GizmoStyle.strokeAndFill(LINE_ALPHA | GREEN, 2, FILL_ALPHA | GREEN));
				}
			}
		}
	}

	private boolean isSlimeChunk(int x, int z) {
		return known.computeIfAbsent(((long) x << 32) ^ (z & 0xFFFFFFFFL), key -> slimesIn(seed, x, z));
	}

	/** The game's own test for it. The int sums overflow on purpose, the same way they do in the game. */
	private static boolean slimesIn(long worldSeed, int x, int z) {
		return new Random(worldSeed + (long) (x * x * 4987142) + (long) (x * 5947611) + (long) (z * z) * 4392871L
				+ (long) (z * 389711) ^ 987234911L).nextInt(10) == 0;
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		shapes.draw(camera, false);
	}

	private void forget() {
		shapes.clear();
		known.clear();
		hasSeed = false;
		seed = 0;
		builtFor = NO_CHUNK;
	}

	@Override
	protected void onDeactivate() {
		forget();
	}

	@Override
	protected void onWorldLeft() {
		forget();
	}
}
