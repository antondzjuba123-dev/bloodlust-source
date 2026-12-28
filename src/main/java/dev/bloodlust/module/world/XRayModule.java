package dev.bloodlust.module.world;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

/**
 * Shows ores behind other blocks, in one of two ways. Either every block you did not ask for is left out when the world
 * is drawn. It is still there: you can stand on it, mine it and bump into it. Or the world looks the way it always does,
 * and the ores you picked are outlined through it.
 */
public final class XRayModule extends Module {
	/** Light never reaches ores inside stone, so without this they would be drawn black. */
	private static final float EXTRA_BRIGHTNESS = 16;

	public final ModeSetting<XRayView> view = add(new ModeSetting<>("view", "View", XRayView.ONLY_ORES));
	public final MultiSetting<OreGroup> groups = add(new MultiSetting<>("groups", "Show", OreGroup.class,
			EnumSet.range(OreGroup.DIAMOND, OreGroup.QUARTZ)));
	public final MultiSetting<OreGroup> highlighted = add(new MultiSetting<>("highlighted", "Highlight", OreGroup.class,
			EnumSet.of(OreGroup.DIAMOND)));
	public final NumberSetting range = add(new NumberSetting("range", "Range", 48, 16, 96, 8, " blocks"));

	/** What to draw, or null to draw everything. Volatile because chunks are built on worker threads. */
	private volatile @Nullable Set<Block> visible;
	/** The groups that {@link #visible} was made from, or null while everything is drawn. */
	private @Nullable Set<OreGroup> applied;
	private final OreHighlighter highlighter = new OreHighlighter();

	public XRayModule() {
		super("xray", "X-Ray", "Shows hidden ores", Category.WORLD, Icon.GEM);
		setKey(InputConstants.KEY_X);
		groups.showWhen(() -> view.get() == XRayView.ONLY_ORES);
		highlighted.showWhen(() -> view.get() == XRayView.NORMAL_WORLD);
		range.showWhen(() -> view.get() == XRayView.NORMAL_WORLD);
	}

	/** Safe to call from any thread. */
	public BlockState filter(BlockState state) {
		Set<Block> shown = visible;
		return shown == null || shown.contains(state.getBlock()) ? state : Blocks.AIR.defaultBlockState();
	}

	/** Safe to call from any thread. Covers the water inside waterlogged blocks as well. */
	public FluidState filter(FluidState fluid) {
		Set<Block> shown = visible;
		return shown == null || fluid.isEmpty() || shown.contains(fluid.createLegacyBlock().getBlock())
				? fluid
				: Fluids.EMPTY.defaultFluidState();
	}

	public float brighten(float brightness) {
		return visible == null ? brightness : Math.max(brightness, EXTRA_BRIGHTNESS);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (view.get() == XRayView.ONLY_ORES) {
			highlighter.clear();
			showOnly(groups.get());
		} else {
			showOnly(null);
			highlighter.update(player, highlighted.get(), range.get());
		}
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		highlighter.draw(camera);
	}

	@Override
	protected void onDeactivate() {
		highlighter.clear();
		showOnly(null);
	}

	/** Chunks remember how they were drawn, so every change means drawing them all again. */
	private void showOnly(@Nullable Set<OreGroup> wanted) {
		if (Objects.equals(wanted, applied)) {
			return;
		}

		applied = wanted;
		visible = wanted == null ? null : OreGroup.blocksOf(wanted);
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.level != null) {
			minecraft.levelRenderer.allChanged();
		}
	}
}
