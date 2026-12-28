package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.Labeled;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Marks beds and respawn anchors through walls. */
public final class BedFinderModule extends Module {
	/** Few of these are ever in range, and a long list of boxes would only cost frames. */
	private static final int MAX_SHOWN = 500;
	private static final int BED_RGB = 0x7BE495;
	private static final int ANCHOR_RGB = 0xB98AFF;

	public final MultiSetting<Kind> kinds = add(new MultiSetting<>("kinds", "Show", Kind.class,
			EnumSet.of(Kind.BEDS, Kind.ANCHORS)));
	public final NumberSetting range = add(new NumberSetting("range", "Range", 64, 16, 96, 8, " blocks"));

	private final BlockSearch search = new BlockSearch();
	private Set<Kind> colorsFor = Set.of();
	private Map<Block, Integer> colors = Map.of();

	public BedFinderModule() {
		super("bed_finder", "Bed Finder", "See beds and respawn anchors through walls", Category.WORLD, Icon.MAP_PIN);
		alsoKnownAs("BedESP", "AnchorESP");
	}

	/** How many are being shown. */
	public int found() {
		return isActive() ? search.count() : 0;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (!kinds.get().equals(colorsFor)) {
			colorsFor = kinds.get();
			colors = colorsOf(colorsFor);
		}

		search.update(player, colors, range.get(), MAX_SHOWN);
	}

	private static Map<Block, Integer> colorsOf(Set<Kind> kinds) {
		Map<Block, Integer> colors = new HashMap<>();

		if (kinds.contains(Kind.BEDS)) {
			for (Block block : BuiltInRegistries.BLOCK) {
				if (block.defaultBlockState().is(BlockTags.BEDS)) {
					colors.put(block, BED_RGB);
				}
			}
		}

		if (kinds.contains(Kind.ANCHORS)) {
			colors.put(Blocks.RESPAWN_ANCHOR, ANCHOR_RGB);
		}

		return colors;
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		search.draw(camera);
	}

	@Override
	protected void onDeactivate() {
		search.clear();
	}

	@Override
	protected void onWorldLeft() {
		search.clear();
	}

	/** The things Bed Finder can show. */
	public enum Kind implements Labeled {
		BEDS("Beds"),
		ANCHORS("Respawn anchors");

		private final String label;

		Kind(String label) {
			this.label = label;
		}

		@Override
		public String label() {
			return label;
		}
	}
}
