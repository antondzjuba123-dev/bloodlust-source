package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.Clutter;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightTexture.class)
abstract class LightTextureMixin {
	/** The first number read from the options here is the darkness effect, the second is the brightness. */
	@ModifyExpressionValue(
			method = "updateLightTexture",
			at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 1))
	private float bloodlust$fullbright(float brightness) {
		return Bloodlust.modules().xray.brighten(Bloodlust.modules().fullbright.apply(brightness));
	}

	/** The darkness effect makes the light pulse. */
	@ModifyExpressionValue(
			method = "updateLightTexture",
			at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 0))
	private float bloodlust$hideDarkness(float strength) {
		return Bloodlust.modules().clearView.hides(Clutter.BLINDNESS) ? 0 : strength;
	}
}
