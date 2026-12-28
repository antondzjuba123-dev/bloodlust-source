package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DeltaTracker.Timer.class)
abstract class DeltaTrackerTimerMixin {
	@ModifyExpressionValue(
			method = "advanceGameTime",
			at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/floats/FloatUnaryOperator;apply(F)F"))
	private float bloodlust$gameSpeed(float millisPerTick) {
		return Bloodlust.modules().timer.apply(millisPerTick);
	}
}
