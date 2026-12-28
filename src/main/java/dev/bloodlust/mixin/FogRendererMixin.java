package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.Clutter;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
	@Unique
	private static final float BLOODLUST$FAR_AWAY = 1.0E6F;

	/** The last thing the game fills in before it sends the fog to the graphics card. */
	@Inject(
			method = "setupFog",
			at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/fog/FogData;renderDistanceEnd:F", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
	private void bloodlust$clearFog(Camera camera, int renderDistance, DeltaTracker deltaTracker, float darkness,
			ClientLevel level, CallbackInfoReturnable<Vector4f> info, @Local FogData fog) {
		if (Bloodlust.modules().clearView.hides(Clutter.FOG)) {
			fog.environmentalStart = BLOODLUST$FAR_AWAY;
			fog.environmentalEnd = BLOODLUST$FAR_AWAY + 1;
			fog.renderDistanceStart = BLOODLUST$FAR_AWAY;
			fog.renderDistanceEnd = BLOODLUST$FAR_AWAY + 1;
		}
	}

	@ModifyReturnValue(method = "computeFogColor", at = @At("RETURN"))
	private Vector4f bloodlust$paintHorizon(Vector4f color, Camera camera, float partialTick, ClientLevel level,
			int renderDistance, float darkness) {
		return camera.getFluidInCamera() == FogType.NONE
				? Bloodlust.modules().customSky.paintHorizon(color, level.dimensionType())
				: color;
	}
}
