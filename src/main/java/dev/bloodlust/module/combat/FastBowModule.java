package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.BowItem;

/** Lets go of the bow at the right moment, for as long as you hold the button down. */
public final class FastBowModule extends Module {
	public final NumberSetting power = add(new NumberSetting("power", "Shoot at", 100, 20, 100, 5, "% power"));

	public FastBowModule() {
		super("fast_bow", "Fast Bow", "Shoots as you hold the button", Category.COMBAT, Icon.ARROW_RELEASE);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.gameMode != null && player.isUsingItem() && player.getUseItem().getItem() instanceof BowItem
				&& BowItem.getPowerForTime(player.getTicksUsingItem()) * 100 >= power.get()) {
			minecraft.gameMode.releaseUsingItem(player);
		}
	}
}
