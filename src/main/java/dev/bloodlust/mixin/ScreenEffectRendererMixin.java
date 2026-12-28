package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.Clutter;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
	@WrapWithCondition(
			method = "renderScreenEffect",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderFire(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
	private boolean bloodlust$hideFire(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite) {
		return !Bloodlust.modules().clearView.hides(Clutter.FIRE);
	}
}
