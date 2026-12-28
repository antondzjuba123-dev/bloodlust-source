package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@ModifyReturnValue(method = "getFrictionInfluencedSpeed", at = @At("RETURN"))
	private float bloodlust$applySpeed(float acceleration) {
		return (Object) this instanceof LocalPlayer player
				? Bloodlust.modules().speed.apply(player, acceleration)
				: acceleration;
	}

	@ModifyReturnValue(method = "getJumpPower()F", at = @At("RETURN"))
	private float bloodlust$highJump(float power) {
		return (Object) this instanceof LocalPlayer player ? Bloodlust.modules().highJump.apply(player, power) : power;
	}

	@ModifyReturnValue(method = "maxUpStep", at = @At("RETURN"))
	private float bloodlust$stepHeight(float height) {
		return (Object) this instanceof LocalPlayer player ? Bloodlust.modules().step.apply(player, height) : height;
	}
}
