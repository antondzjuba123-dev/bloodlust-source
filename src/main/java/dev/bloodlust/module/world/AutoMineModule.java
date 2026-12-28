package dev.bloodlust.module.world;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.visuals.FreecamModule;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Keeps mining whatever the crosshair is on. Together with Auto Walk it digs a tunnel. */
public final class AutoMineModule extends Module {
	public final BooleanSetting lavaStop = add(new BooleanSetting("lava_stop", "Stop in front of lava", true));

	private final FreecamModule freecam;
	private boolean mining;

	public AutoMineModule(FreecamModule freecam) {
		super("auto_mine", "Auto Mine", "Mines what you look at", Category.WORLD, Icon.SHOVEL);
		this.freecam = freecam;
	}

	/** While this is true, the mouse button must not stop the mining. */
	public boolean isMining() {
		return mining && isActive();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		mining = false;

		if (minecraft.gameMode == null || minecraft.level == null || freecam.isActive() || player.isUsingItem()
				|| minecraft.options.keyAttack.isDown()
				|| !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
			return;
		}

		BlockPos pos = hit.getBlockPos();

		if (lavaStop.get() && touchesLava(player, pos)) {
			setEnabled(false);
			Bloodlust.toasts().warn("Auto Mine stopped", "There is lava behind this block");
			return;
		}

		mining = true;

		if (minecraft.gameMode.continueDestroyBlock(pos, hit.getDirection())) {
			minecraft.level.addBreakingBlockEffect(pos, hit.getDirection());
			player.swing(InteractionHand.MAIN_HAND);
		}
	}

	private static boolean touchesLava(LocalPlayer player, BlockPos pos) {
		for (Direction side : Direction.values()) {
			if (player.level().getFluidState(pos.relative(side)).is(FluidTags.LAVA)) {
				return true;
			}
		}

		return false;
	}

	@Override
	protected void onDeactivate() {
		mining = false;
	}
}
