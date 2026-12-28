package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
	@ModifyExpressionValue(
			method = "aiStep",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Input;sprint()Z"))
	private boolean bloodlust$autoSprint(boolean pressed) {
		return pressed || Bloodlust.modules().autoSprint.isActive();
	}

	@Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
	private void bloodlust$stayInBlocks(double x, double z, CallbackInfo info) {
		if (Bloodlust.modules().noPush.ignoresBlocks()) {
			info.cancel();
		}
	}

	@ModifyReturnValue(method = "canStartSprinting", at = @At("RETURN"))
	private boolean bloodlust$walkIntoCriticals(boolean canSprint) {
		return canSprint && !Bloodlust.modules().criticals.blocksSprinting();
	}

	@ModifyReturnValue(method = "itemUseSpeedMultiplier", at = @At("RETURN"))
	private float bloodlust$fullSpeedWithItems(float multiplier) {
		return Bloodlust.modules().noSlow.ignoresItems() ? Math.max(multiplier, 1) : multiplier;
	}

	@ModifyReturnValue(method = "isSlowDueToUsingItem", at = @At("RETURN"))
	private boolean bloodlust$sprintWithItems(boolean slow) {
		return slow && !Bloodlust.modules().noSlow.ignoresItems();
	}

	@ModifyArg(
			method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;pick(DFZ)Lnet/minecraft/world/phys/HitResult;"),
			index = 2)
	private static boolean bloodlust$pointAtLiquids(boolean liquids) {
		return liquids || Bloodlust.modules().liquidPlace.hitsLiquids();
	}
}
