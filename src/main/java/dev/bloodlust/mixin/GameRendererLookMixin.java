package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererLookMixin {
	/** The hand is drawn with a fixed field of view, which stays as it is. */
	@ModifyReturnValue(method = "getFov", at = @At("RETURN"))
	private float bloodlust$fieldOfView(float fieldOfView, Camera camera, float partialTick, boolean forWorld) {
		return forWorld ? Bloodlust.modules().fovChanger.apply(fieldOfView) : fieldOfView;
	}

	/** Used for both the world and the hand, so the hand stops swaying with the walk as well. */
	@Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
	private void bloodlust$noBobbing(PoseStack pose, float partialTick, CallbackInfo info) {
		if (Bloodlust.modules().noBob.stopsBobbing()) {
			info.cancel();
		}
	}
}
