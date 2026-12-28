package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BowItem;

/**
 * Shoots and draws again at once, so a bow fires as fast as it can. Fast Bow only lets go; the game then waits a few
 * ticks before the next draw, which this module skips.
 */
public final class BowSpamModule extends Module {
	public final NumberSetting power = add(new NumberSetting("power", "Shoot at", 100, 20, 100, 5, "% power"));
	public final BooleanSetting holdOnly = add(new BooleanSetting("hold_only", "Only while holding the button", true));

	private boolean drawing;

	public BowSpamModule() {
		super("bow_spam", "Bow Spam", "Keeps shooting arrows as fast as the bow allows", Category.COMBAT, Icon.BOW);
		alsoKnownAs("BowSpammer", "RapidFire");
	}

	/** While this is true the game must not let go of the bow just because the use button is up. */
	public boolean isDrawing() {
		return drawing && isActive();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		InteractionHand hand = bowHand(player);
		drawing = false;

		if (minecraft.screen != null || minecraft.gameMode == null || hand == null
				|| holdOnly.get() && !minecraft.options.keyUse.isDown()) {
			return;
		}

		if (player.isUsingItem()) {
			if (!(player.getUseItem().getItem() instanceof BowItem)) {
				return;
			}

			if (BowItem.getPowerForTime(player.getTicksUsingItem()) * 100 < power.get()) {
				drawing = true;
				return;
			}

			minecraft.gameMode.releaseUsingItem(player);
		}

		if (!player.isHandsBusy()) {
			minecraft.gameMode.useItem(player, hand);
			drawing = player.isUsingItem();
		}
	}

	/** The hand the bow is in, or null. The main hand wins. */
	private static InteractionHand bowHand(LocalPlayer player) {
		if (player.isUsingItem() && player.getUseItem().getItem() instanceof BowItem) {
			return player.getUsedItemHand();
		}

		if (player.getMainHandItem().getItem() instanceof BowItem) {
			return InteractionHand.MAIN_HAND;
		}

		return player.getOffhandItem().getItem() instanceof BowItem ? InteractionHand.OFF_HAND : null;
	}

	@Override
	protected void onDeactivate() {
		drawing = false;
	}

	@Override
	protected void onWorldLeft() {
		drawing = false;
	}
}
