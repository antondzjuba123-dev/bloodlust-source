package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Gets into a free bed that is within reach once it is night or a thunderstorm. It does not walk anywhere: stand near
 * the bed and it does the rest. Beds that would explode, like those in the Nether, are never touched.
 */
public final class AutoSleepModule extends Module {
	private static final int TICKS_BETWEEN_TRIES = 100;
	private static final int TICKS_BETWEEN_SCANS = 10;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 4, 1, 5, 1, " blocks"));
	public final BooleanSetting nightOnly = add(new BooleanSetting("night_only", "Only at night or in a storm", true));
	public final BooleanSetting stopWhenAwake = add(new BooleanSetting("stop_when_awake", "Stop once you are up", true));

	/** Whether the player already slept this night. */
	private boolean slept;
	private int pause;

	public AutoSleepModule() {
		super("auto_sleep", "Auto Sleep", "Gets into a bed nearby at night", Category.PLAYER, Icon.HOURGLASS);
		alsoKnownAs("AutoBed", "SkipNight");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Level level = player.level();

		if (player.isSleeping()) {
			slept = true;
			return;
		}

		if (!level.isDarkOutside()) {
			slept = false;
		}

		if (pause > 0) {
			pause--;
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.gameMode == null || minecraft.screen != null || player.isShiftKeyDown()
				|| slept && stopWhenAwake.get() || nightOnly.get() && !level.isDarkOutside()) {
			return;
		}

		BlockPos bed = findBed(player);

		if (bed == null) {
			pause = TICKS_BETWEEN_SCANS;
			return;
		}

		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(bed), Direction.UP, bed, false);

		if (minecraft.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit).consumesAction()) {
			player.swing(InteractionHand.MAIN_HAND);
		}

		// If it worked, the next tick finds you in bed. If not, the server says why, and does not need to hear it often.
		pause = TICKS_BETWEEN_TRIES;
	}

	/** The closest bed in reach that nobody lies in. */
	private @Nullable BlockPos findBed(LocalPlayer player) {
		Level level = player.level();
		int reach = (int) Math.round(range.get());
		BlockPos center = player.blockPosition();
		BlockPos best = null;
		double bestDistance = Double.MAX_VALUE;

		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-reach, -reach, -reach), center.offset(reach, reach, reach))) {
			BlockState state = level.getBlockState(pos);

			if (!(state.getBlock() instanceof BedBlock) || state.getValue(BedBlock.OCCUPIED)) {
				continue;
			}

			double distance = player.distanceToSqr(Vec3.atCenterOf(pos));

			if (distance < bestDistance && player.isWithinBlockInteractionRange(pos, 0) && isSafe(level, pos)) {
				best = pos.immutable();
				bestDistance = distance;
			}
		}

		return best;
	}

	/** In some worlds a bed blows up when you try to sleep in it. */
	private static boolean isSafe(Level level, BlockPos pos) {
		BedRule rule = level.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, pos);
		return !rule.explodes();
	}

	@Override
	protected void onDeactivate() {
		slept = false;
		pause = 0;
	}

	@Override
	protected void onWorldLeft() {
		slept = false;
		pause = 0;
	}
}
