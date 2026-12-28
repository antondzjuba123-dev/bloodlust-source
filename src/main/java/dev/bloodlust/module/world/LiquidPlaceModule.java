package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.BlockItem;

/** Lets you point at water and lava while you hold a block, and place it right there. */
public final class LiquidPlaceModule extends Module {
	public LiquidPlaceModule() {
		super("liquid_place", "Liquid Place", "Build on water and lava", Category.WORLD, Icon.DROPLETS);
		alsoKnownAs("LiquidInteract");
	}

	/** Whether the crosshair should stop at the surface. From below it would never get past the first bit of water. */
	public boolean hitsLiquids() {
		LocalPlayer player = Minecraft.getInstance().player;
		return isActive() && player != null && !player.isEyeInFluid(FluidTags.WATER) && !player.isEyeInFluid(FluidTags.LAVA)
				&& (player.getMainHandItem().getItem() instanceof BlockItem
						|| player.getOffhandItem().getItem() instanceof BlockItem);
	}
}
