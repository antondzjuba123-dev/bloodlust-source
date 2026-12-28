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
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Finds blocks of the chosen groups around the player and outlines them through walls. The world itself is drawn as
 * usual. Blocks of one group that touch share an outline.
 */
final class OreHighlighter {
	private static final int SECTION_SIZE = 16;
	/** More outlines than this would cost too many frames. The closest ones win. */
	private static final int MAX_SHOWN = 1000;
	/** Looking through the blocks is spread over many ticks, and takes about this long in each of them. */
	private static final long SEARCH_NANOS_PER_TICK = 1_500_000;
	private static final int TICKS_BETWEEN_ROUNDS = 20;
	private static final int TICKS_BETWEEN_OUTLINES = 5;

	private static final float LINE_WIDTH = 2;
	private static final int LINE_ALPHA = 0xFF000000;
	private static final int FILL_ALPHA = 0x38000000;

	private final Map<SectionPos, List<Ore>> found = new HashMap<>();
	private final Deque<SectionPos> waiting = new ArrayDeque<>();
	private List<Outline> shown = List.of();
	private final WorldShapes shapes = new WorldShapes();
	private Set<OreGroup> groups = Set.of();
	private Map<Block, OreGroup> wanted = Map.of();
	private @Nullable Level level;
	private int untilNextRound;
	private int untilNextOutlines;

	/** Runs every tick while ores should be highlighted. */
	void update(LocalPlayer player, Set<OreGroup> wantedGroups, double range) {
		if (player.level() != level || !wantedGroups.equals(groups)) {
			clear();
			level = player.level();
			groups = wantedGroups;
			wanted = OreGroup.lookUp(wantedGroups);
		}

		boolean changed = refreshMined();
		search(player, range);

		if (changed || untilNextOutlines-- <= 0) {
			untilNextOutlines = TICKS_BETWEEN_OUTLINES;
			shown = outline(player, range);
			build();
		}
	}

	void clear() {
		found.clear();
		waiting.clear();
		shown = List.of();
		shapes.clear();
		groups = Set.of();
		wanted = Map.of();
		level = null;
		untilNextRound = 0;
		untilNextOutlines = 0;
	}

	/** Looks again where an outlined block has gone, so that mined ore loses its outline right away. */
	private boolean refreshMined() {
		Set<SectionPos> outdated = new HashSet<>();

		for (Outline outline : shown) {
			if (groupAt(outline.ore.pos) != outline.ore.group) {
				outdated.add(SectionPos.of(outline.ore.pos));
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
		List<Ore> ores = oresIn(pos);

		if (ores.isEmpty()) {
			found.remove(pos);
		} else {
			found.put(pos, ores);
		}
	}

	private List<Ore> oresIn(SectionPos pos) {
		LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x(), pos.z());

		if (chunk == null) {
			return List.of();
		}

		LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(pos.y()));

		// Each section has a list of the kinds of blocks in it, so most of them are done at this point.
		if (section.hasOnlyAir() || !section.maybeHas(state -> wanted.containsKey(state.getBlock()))) {
			return List.of();
		}

		List<Ore> ores = new ArrayList<>();

		for (int y = 0; y < SECTION_SIZE; y++) {
			for (int z = 0; z < SECTION_SIZE; z++) {
				for (int x = 0; x < SECTION_SIZE; x++) {
					OreGroup group = wanted.get(section.getBlockState(x, y, z).getBlock());

					if (group != null) {
						addUnlessBuried(ores, new Ore(pos.origin().offset(x, y, z), group));
					}
				}
			}
		}

		return ores;
	}

	/** The inside of a lake or a big vein has nothing to outline. */
	private void addUnlessBuried(List<Ore> ores, Ore ore) {
		for (Direction side : Direction.values()) {
			if (groupAt(ore.pos.relative(side)) != ore.group) {
				ores.add(ore);
				return;
			}
		}
	}

	private @Nullable OreGroup groupAt(BlockPos pos) {
		return wanted.get(level.getBlockState(pos).getBlock());
	}

	private List<Outline> outline(LocalPlayer player, double range) {
		SectionPos center = SectionPos.of(player.blockPosition());
		List<SectionPos> sections = found.keySet().stream()
				.sorted(Comparator.comparingDouble(pos -> pos.distSqr(center))).toList();
		List<Outline> outlines = new ArrayList<>();

		for (SectionPos section : sections) {
			for (Ore ore : found.get(section)) {
				if (ore.pos.distToCenterSqr(player.position()) <= range * range) {
					outlines.add(outline(ore));

					if (outlines.size() == MAX_SHOWN) {
						return outlines;
					}
				}
			}
		}

		return outlines;
	}

	/** The sides and edges of this block that are on the outside of its vein. */
	private Outline outline(Ore ore) {
		List<Direction> sides = new ArrayList<>();
		List<Edge> edges = new ArrayList<>();

		for (Direction side : Direction.values()) {
			boolean touching = groupAt(ore.pos.relative(side)) == ore.group;

			if (!touching) {
				sides.add(side);
			}

			for (Direction other : Direction.values()) {
				// Every edge lies between two sides. Comparing the axes picks each pair once.
				if (side.getAxis().ordinal() < other.getAxis().ordinal() && isEdge(ore, side, other, touching)) {
					edges.add(edge(ore.pos, side, other));
				}
			}
		}

		return new Outline(ore, sides, edges);
	}

	/** An outer corner of the vein, or an inner one. In between, the surface just goes on. */
	private boolean isEdge(Ore ore, Direction side, Direction other, boolean touching) {
		boolean touchingOther = groupAt(ore.pos.relative(other)) == ore.group;

		if (touching != touchingOther) {
			return false;
		}

		return !touching || groupAt(ore.pos.relative(side).relative(other)) != ore.group;
	}

	private static Edge edge(BlockPos pos, Direction side, Direction other) {
		Vec3 toSide = Vec3.atLowerCornerOf(side.getUnitVec3i());
		Vec3 toOther = Vec3.atLowerCornerOf(other.getUnitVec3i());
		Vec3 middle = Vec3.atCenterOf(pos).add(toSide.scale(0.5)).add(toOther.scale(0.5));
		Vec3 along = toSide.cross(toOther).scale(0.5);
		return new Edge(middle.subtract(along), middle.add(along));
	}

	private void build() {
		shapes.clear();

		for (Outline outline : shown) {
			Vec3 corner = Vec3.atLowerCornerOf(outline.ore.pos);
			int rgb = outline.ore.group.rgb();
			shapes.group(corner.add(0.5, 0.5, 0.5), 1);

			for (Direction side : outline.sides) {
				shapes.face(corner, corner.add(1, 1, 1), side, GizmoStyle.fill(FILL_ALPHA | rgb));
			}

			for (Edge edge : outline.edges) {
				shapes.line(edge.from, edge.to, LINE_ALPHA | rgb, LINE_WIDTH);
			}
		}
	}

	/** Runs every frame. */
	void draw(Camera camera) {
		shapes.draw(camera, true);
	}

	private record Ore(BlockPos pos, OreGroup group) {
	}

	private record Edge(Vec3 from, Vec3 to) {
	}

	private record Outline(Ore ore, List<Direction> sides, List<Edge> edges) {
	}
}
