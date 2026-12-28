package dev.bloodlust.module.world;

import dev.bloodlust.module.WorldShapes;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

/**
 * Finds the blocks of some chosen kinds around the player, a little in each tick, and draws a box around each one
 * through walls. Every kind has its own colour. Blocks buried inside a bigger lump of them are left out.
 */
final class BlockSearch {
	private static final int SECTION_SIZE = 16;
	private static final long SEARCH_NANOS_PER_TICK = 1_500_000;
	private static final int TICKS_BETWEEN_ROUNDS = 20;
	private static final int TICKS_BETWEEN_RESULTS = 5;
	private static final float LINE_WIDTH = 2;
	private static final int LINE_ALPHA = 0xFF000000;
	private static final int FILL_ALPHA = 0x30000000;

	private final Map<SectionPos, List<Hit>> found = new HashMap<>();
	private final Deque<SectionPos> waiting = new ArrayDeque<>();
	private final WorldShapes shapes = new WorldShapes();
	private List<Hit> result = List.of();
	private Map<Block, Integer> wanted = Map.of();
	private @Nullable Level level;
	private int untilNextRound;
	private int untilNextResult;

	/**
	 * Runs every tick while the blocks should be shown.
	 *
	 * @param colors the blocks to look for, each with its colour
	 * @param limit  at most this many are shown, the closest ones first
	 */
	void update(LocalPlayer player, Map<Block, Integer> colors, double range, int limit) {
		if (player.level() != level || !colors.equals(wanted)) {
			clear();
			level = player.level();
			wanted = Map.copyOf(colors);
		}

		boolean changed = refreshMined();
		search(player, range);

		if (changed || untilNextResult-- <= 0) {
			untilNextResult = TICKS_BETWEEN_RESULTS;
			List<Hit> next = collect(player, range, limit);

			if (!next.equals(result)) {
				result = next;
				build();
			}
		}
	}

	/** How many blocks are shown. */
	int count() {
		return result.size();
	}

	void draw(Camera camera) {
		shapes.draw(camera, true);
	}

	void clear() {
		found.clear();
		waiting.clear();
		result = List.of();
		shapes.clear();
		wanted = Map.of();
		level = null;
		untilNextRound = 0;
		untilNextResult = 0;
	}

	/** Looks again where a shown block has gone, so that a mined one loses its box right away. */
	private boolean refreshMined() {
		Set<SectionPos> outdated = new HashSet<>();

		for (Hit hit : result) {
			if (!wanted.containsKey(level.getBlockState(hit.pos).getBlock())) {
				outdated.add(SectionPos.of(hit.pos));
			}
		}

		outdated.forEach(this::look);
		return !outdated.isEmpty();
	}

	/** Goes through everything in range again and again, from the player outwards. */
	private void search(LocalPlayer player, double range) {
		if (untilNextRound > 0) {
			untilNextRound--;
		} else if (waiting.isEmpty()) {
			untilNextRound = TICKS_BETWEEN_ROUNDS;
			startRound(player, range);
		}

		long end = System.nanoTime() + SEARCH_NANOS_PER_TICK;

		while (!waiting.isEmpty() && System.nanoTime() < end) {
			look(waiting.poll());
		}
	}

	private void startRound(LocalPlayer player, double range) {
		SectionPos center = SectionPos.of(player.blockPosition());
		List<SectionPos> around = SectionPos.cube(center, (int) Math.ceil(range / SECTION_SIZE))
				.filter(pos -> pos.y() >= level.getMinSectionY() && pos.y() <= level.getMaxSectionY())
				.sorted(Comparator.comparingDouble(pos -> pos.distSqr(center)))
				.toList();
		found.keySet().retainAll(new HashSet<>(around));
		waiting.addAll(around);
	}

	private void look(SectionPos pos) {
		List<Hit> hits = hitsIn(pos);

		if (hits.isEmpty()) {
			found.remove(pos);
		} else {
			found.put(pos, hits);
		}
	}

	private List<Hit> hitsIn(SectionPos pos) {
		LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x(), pos.z());

		if (chunk == null) {
			return List.of();
		}

		LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(pos.y()));

		// Each section has a list of the kinds of blocks in it, so most of them are done at this point.
		if (section.hasOnlyAir() || !section.maybeHas(state -> wanted.containsKey(state.getBlock()))) {
			return List.of();
		}

		List<Hit> hits = new ArrayList<>();

		for (int y = 0; y < SECTION_SIZE; y++) {
			for (int z = 0; z < SECTION_SIZE; z++) {
				for (int x = 0; x < SECTION_SIZE; x++) {
					Integer rgb = wanted.get(section.getBlockState(x, y, z).getBlock());

					if (rgb != null) {
						addUnlessBuried(hits, new Hit(pos.origin().offset(x, y, z), rgb));
					}
				}
			}
		}

		return hits;
	}

	/** The inside of a big lump has nothing to mark. */
	private void addUnlessBuried(List<Hit> hits, Hit hit) {
		for (Direction side : Direction.values()) {
			if (!wanted.containsKey(level.getBlockState(hit.pos.relative(side)).getBlock())) {
				hits.add(hit);
				return;
			}
		}
	}

	private List<Hit> collect(LocalPlayer player, double range, int limit) {
		SectionPos center = SectionPos.of(player.blockPosition());
		List<SectionPos> sections = found.keySet().stream()
				.sorted(Comparator.comparingDouble(pos -> pos.distSqr(center))).toList();
		List<Hit> hits = new ArrayList<>();

		for (SectionPos section : sections) {
			for (Hit hit : found.get(section)) {
				if (hit.pos.distToCenterSqr(player.position()) <= range * range) {
					hits.add(hit);
				}
			}
		}

		if (hits.size() > limit) {
			hits.sort(Comparator.comparingDouble(hit -> hit.pos.distToCenterSqr(player.position())));
			return List.copyOf(hits.subList(0, limit));
		}

		return List.copyOf(hits);
	}

	private void build() {
		shapes.clear();

		for (Hit hit : result) {
			BlockState state = level.getBlockState(hit.pos);
			AABB bounds = state.getShape(level, hit.pos).isEmpty()
					? new AABB(hit.pos)
					: state.getShape(level, hit.pos).bounds().move(hit.pos);
			shapes.group(bounds);
			shapes.box(bounds, GizmoStyle.strokeAndFill(LINE_ALPHA | hit.rgb, LINE_WIDTH, FILL_ALPHA | hit.rgb));
		}
	}

	record Hit(BlockPos pos, int rgb) {
	}
}
