package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.bloodlust.module.world.FastUseModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class FastUseMixin {
	@Shadow
	public @Nullable LocalPlayer player;

	/** The wait after every use of an item. Fast Place changes the same number for blocks, and the two do not clash. */
	@ModifyExpressionValue(method = "startUseItem", at = @At(value = "CONSTANT", args = "intValue=4"))
	private int bloodlust$fastUse(int ticks) {
		return player == null ? ticks : FastUseModule.ticksBetweenUses(player, ticks);
	}
}
