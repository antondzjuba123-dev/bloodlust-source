package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.mixin.FishingHookAccessor;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Reels in as soon as a fish bites and casts again. The first cast is up to the player. */
public final class AutoFishModule extends Module {
	private static final int TICKS_PER_SECOND = 20;
	private static final int REACTION_TICKS = 3;

	public final BooleanSetting recast = add(new BooleanSetting("recast", "Cast again", true));
	public final NumberSetting delay = add(new NumberSetting("delay", "Wait before casting", 1, 0.5, 5, 0.5, " s"));
	public final BooleanSetting spareRod = add(new BooleanSetting("spare_rod", "Stop before the rod breaks", true));

	/** The server takes a moment to remove the hook. Using the rod again before that would cast too early. */
	private @Nullable FishingHook reeledIn;
	private int biteTicks;
	private int ticksUntilCast;

	public AutoFishModule() {
		super("auto_fish", "Auto Fish", "Reels in and casts again", Category.PLAYER, Icon.FISH);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		FishingHook hook = player.fishing;

		if (hook == null) {
			biteTicks = 0;
			reeledIn = null;

			if (ticksUntilCast > 0 && --ticksUntilCast == 0) {
				cast(player);
			}
		} else if (hook != reeledIn) {
			ticksUntilCast = 0;
			biteTicks = ((FishingHookAccessor) hook).bloodlust$isBiting() ? biteTicks + 1 : 0;

			if (biteTicks >= REACTION_TICKS && useRod(player)) {
				reeledIn = hook;
				ticksUntilCast = recast.get() ? (int) Math.round(delay.get() * TICKS_PER_SECOND) : 0;
			}
		}
	}

	private void cast(LocalPlayer player) {
		InteractionHand hand = rodHand(player);

		if (hand != null && !(spareRod.get() && ItemStats.isWornOut(player.getItemInHand(hand)))) {
			useRod(player);
		}
	}

	private static boolean useRod(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		InteractionHand hand = rodHand(player);

		if (hand == null || minecraft.gameMode == null || player.containerMenu != player.inventoryMenu) {
			return false;
		}

		minecraft.gameMode.useItem(player, hand);
		player.swing(hand);
		return true;
	}

	private static @Nullable InteractionHand rodHand(LocalPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);

			if (stack.getItem() instanceof FishingRodItem) {
				return hand;
			}
		}

		return null;
	}

	@Override
	protected void onDeactivate() {
		reeledIn = null;
		biteTicks = 0;
		ticksUntilCast = 0;
	}
}
