package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Puts torches from the hotbar on dark ground around you, where mobs could spawn. */
public final class AutoTorchModule extends Module {
	/** Torches that were put down and that are remembered, to keep the next one away from them. */
	private static final int REMEMBERED = 64;
	/** Places a torch could not be put on, remembered so that the same ones are not tried over and over. */
	private static final int REMEMBERED_FAILURES = 32;
	private static final int ROWS_BELOW = 2;
	private static final int ROWS_ABOVE = 1;

	public final NumberSetting lightLevel = add(new NumberSetting("light_level", "Place below light", 0, 0, 7, 1, ""));
	public final NumberSetting range = add(new NumberSetting("range", "Range", 4, 2, 5, 1, " blocks"));
	public final NumberSetting spacing = add(new NumberSetting("spacing", "Space between torches", 4, 1, 12, 1,
			" blocks"));
	public final NumberSetting delay = add(new NumberSetting("delay", "Wait between torches", 4, 1, 20, 1, " ticks"));
	public final BooleanSetting skipSunlit = add(new BooleanSetting("skip_sunlit", "Skip sunlit places", true));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private final List<BlockPos> placed = new ArrayList<>();
	private final List<BlockPos> failed = new ArrayList<>();
	private int untilNext;

	public AutoTorchModule() {
		super("auto_torch", "Auto Torch", "Lights up dark spots", Category.WORLD, Icon.LIGHTBULB);
		alsoKnownAs("TorchPlacer", "AutoLight");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (untilNext-- > 0 || minecraft.gameMode == null || minecraft.screen != null || player.isUsingItem()
				|| player.isHandsBusy()) {
			return;
		}

		int slot = BlockPlacer.find(player, AutoTorchModule::isTorch);

		if (slot == BlockPlacer.NOT_FOUND) {
			return;
		}

		BlockPos spot = findSpot(player);

		if (spot == null) {
			return;
		}

		untilNext = delay.get().intValue() - 1;

		if (BlockPlacer.place(player, spot, hotbar, slot)) {
			remember(placed, spot, REMEMBERED);
		} else {
			remember(failed, spot, REMEMBERED_FAILURES);
		}
	}

	private static boolean isTorch(ItemStack stack) {
		return stack.is(Items.TORCH) || stack.is(Items.SOUL_TORCH);
	}

	/** The closest dark place within reach where a torch can stand on solid ground. */
	private @Nullable BlockPos findSpot(LocalPlayer player) {
		Level level = player.level();
		int reach = range.get().intValue();
		double maxDistance = Math.min(range.get(), player.blockInteractionRange() - 0.5);
		int dark = lightLevel.get().intValue();
		BlockPos center = player.blockPosition();
		BlockPos best = null;
		double bestDistance = Double.MAX_VALUE;

		for (int y = -ROWS_BELOW; y <= ROWS_ABOVE; y++) {
			for (int x = -reach; x <= reach; x++) {
				for (int z = -reach; z <= reach; z++) {
					BlockPos pos = center.offset(x, y, z);
					double distance = pos.distToCenterSqr(player.getEyePosition());

					if (distance < bestDistance && distance <= maxDistance * maxDistance && isDarkSpot(level, pos, dark)
							&& !isTooClose(pos) && !failed.contains(pos)) {
						best = pos.immutable();
						bestDistance = distance;
					}
				}
			}
		}

		return best;
	}

	private boolean isDarkSpot(Level level, BlockPos pos, int dark) {
		if (!level.getBlockState(pos).isAir()) {
			return false;
		}

		BlockPos floor = pos.below();
		BlockState ground = level.getBlockState(floor);

		// A chest or a crafting table would open when clicked instead of taking the torch.
		if (!ground.isFaceSturdy(level, floor, Direction.UP) || ground.hasBlockEntity()
				|| ground.getMenuProvider(level, floor) != null) {
			return false;
		}

		return level.getBrightness(LightLayer.BLOCK, pos) <= dark
				&& (!skipSunlit.get() || level.getBrightness(LightLayer.SKY, pos) <= dark);
	}

	private boolean isTooClose(BlockPos pos) {
		double limit = spacing.get() * spacing.get();
		return placed.stream().anyMatch(torch -> torch.distSqr(pos) < limit);
	}

	private static void remember(List<BlockPos> list, BlockPos pos, int most) {
		if (list.size() == most) {
			list.removeFirst();
		}

		list.add(pos.immutable());
	}

	@Override
	protected void onDeactivate() {
		hotbar.forget();
		placed.clear();
		failed.clear();
		untilNext = 0;
	}

	@Override
	protected void onWorldLeft() {
		onDeactivate();
	}
}
