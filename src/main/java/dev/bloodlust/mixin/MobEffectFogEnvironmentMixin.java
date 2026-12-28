package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.Clutter;
import net.minecraft.client.renderer.fog.environment.MobEffectFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The black fog of the blindness and darkness effects. Without it the game falls back to the normal fog. */
@Mixin(MobEffectFogEnvironment.class)
abstract class MobEffectFogEnvironmentMixin {
	@ModifyReturnValue(method = "isApplicable", at = @At("RETURN"))
	private boolean bloodlust$seeAnyway(boolean applies) {
		return applies && !Bloodlust.modules().clearView.hides(Clutter.BLINDNESS);
	}
}
