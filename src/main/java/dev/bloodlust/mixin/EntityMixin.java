package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
abstract class EntityMixin {
	/** The game draws glow outlines in the team colour. */
	@ModifyReturnValue(method = "getTeamColor", at = @At("RETURN"))
	private int bloodlust$outlineColor(int color) {
		return Bloodlust.outlineColor((Entity) (Object) this).orElse(color);
	}

	@ModifyReturnValue(method = "getPickRadius", at = @At("RETURN"))
	private float bloodlust$hitBoxes(float radius) {
		return Bloodlust.modules().hitBoxes.apply((Entity) (Object) this, radius);
	}

	/** Players who walk into each other push both. */
	@WrapWithCondition(
			method = "push(Lnet/minecraft/world/entity/Entity;)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;push(DDD)V"))
	private boolean bloodlust$noPush(Entity pushed, double x, double y, double z) {
		return !(pushed instanceof LocalPlayer && Bloodlust.modules().noPush.ignoresPlayers());
	}
}
