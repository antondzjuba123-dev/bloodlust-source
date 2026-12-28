package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.TextSetting;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/** Outlines the blocks you choose through walls, each in its own colour. */
public final class BlockEspModule extends Module {
	/** The colours of the blocks you type in, in the order you type them. */
	private static final int[] PALETTE = {0xFF6B81, 0x5CE9E4, 0xFFD042, 0x7BE495, 0xB98AFF, 0xFF9E80, 0x5B82FF, 0xF4EDE6};

	public final TextSetting blocks = add(new TextSetting("blocks", "Blocks", "", "diamond_ore, spawner, chest", 300));
	public final MultiSetting<OreGroup> groups = add(new MultiSetting<>("groups", "Ready-made groups", OreGroup.class,
			EnumSet.of(OreGroup.DIAMOND, OreGroup.DEBRIS)));
	public final NumberSetting range = add(new NumberSetting("range", "Range", 48, 16, 96, 8, " blocks"));
	public final NumberSetting maxShown = add(new NumberSetting("max_shown", "Most shown", 1000, 100, 2000, 100, ""));

	private final BlockSearch search = new BlockSearch();
	private String parsedText = "";
	private Map<Block, Integer> typed = Map.of();
	private List<String> unknown = List.of();

	public BlockEspModule() {
		super("block_esp", "Block ESP", "Outline blocks you choose through walls", Category.WORLD, Icon.BOX);
		alsoKnownAs("BlockFinder", "Search", "BlockHighlight");
	}

	/** How many blocks are being shown. */
	public int found() {
		return isActive() ? search.count() : 0;
	}

	/** The names in the Blocks box that are not blocks, so the interface can point them out. */
	public List<String> unknownNames() {
		parse();
		return unknown;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		parse();
		Map<Block, Integer> colors = new HashMap<>();
		OreGroup.lookUp(groups.get()).forEach((block, group) -> colors.put(block, group.rgb()));
		colors.putAll(typed);
		search.update(player, colors, range.get(), (int) Math.round(maxShown.get()));
	}

	/** Reads the typed names again when they changed. Names that are no block are skipped and listed. */
	private void parse() {
		if (blocks.get().equals(parsedText)) {
			return;
		}

		parsedText = blocks.get();
		Map<Block, Integer> found = new HashMap<>();
		List<String> notBlocks = new ArrayList<>();
		int index = 0;

		for (String part : blocks.parts()) {
			String name = part.toLowerCase(Locale.ROOT).replace(' ', '_');
			Identifier id = Identifier.tryParse(name.contains(":") ? name : "minecraft:" + name);
			Block block = id == null ? null : BuiltInRegistries.BLOCK.getOptional(id).orElse(null);

			if (block == null || block.defaultBlockState().isAir()) {
				notBlocks.add(part);
			} else {
				found.putIfAbsent(block, PALETTE[index++ % PALETTE.length]);
			}
		}

		typed = found;
		unknown = List.copyOf(notBlocks);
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
}
