package dev.bloodlust.mixin;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.Clutter;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
abstract class ParticleEngineMixin {
	@Inject(method = "add", at = @At("HEAD"), cancellable = true)
	private void bloodlust$hideParticles(Particle particle, CallbackInfo info) {
		if (Bloodlust.modules().clearView.hides(Clutter.PARTICLES)) {
			info.cancel();
		}
	}
}
