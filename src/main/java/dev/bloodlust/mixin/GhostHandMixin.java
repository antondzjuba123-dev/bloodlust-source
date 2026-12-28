package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bloodlust.module.world.GhostHandModule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
abstract class GhostHandMixin {
	/** What the crosshair points at, chosen every frame between the nearest block and the nearest mob. */
	@ModifyReturnValue(method = "raycastHitResult", at = @At("RETURN"))
	private HitResult bloodlust$seeThroughMobs(HitResult found, float partialTick, Entity viewer) {
		return GhostHandModule.aimedAt((LocalPlayer) (Object) this, found, partialTick, viewer);
	}
}
