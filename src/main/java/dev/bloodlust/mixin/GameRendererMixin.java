package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.Clutter;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	@Final
	private Camera mainCamera;

	@Shadow
	@Final
	private CrossFrameResourcePool resourcePool;

	/** The hand is drawn with a fixed field of view, which stays as it is. */
	@ModifyReturnValue(method = "getFov", at = @At("RETURN"))
	private float bloodlust$zoom(float fieldOfView, Camera camera, float partialTick, boolean forWorld) {
		return forWorld ? Bloodlust.modules().zoom.apply(fieldOfView) : fieldOfView;
	}

	@Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;extractCamera(F)V"))
	private void bloodlust$renderModules(DeltaTracker deltaTracker, CallbackInfo info) {
		Bloodlust.onWorldRender(minecraft, mainCamera, deltaTracker.getGameTimeDeltaPartialTick(true));
	}

	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void bloodlust$holdStillWhenHurt(PoseStack pose, float partialTick, CallbackInfo info) {
		if (Bloodlust.modules().clearView.hides(Clutter.SHAKE)) {
			info.cancel();
		}
	}

	@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
	private void bloodlust$hideHandInFreecam(float partialTick, boolean sleeping, Matrix4f view, CallbackInfo info) {
		if (Bloodlust.modules().freecam.isActive()) {
			info.cancel();
		}
	}

	@ModifyExpressionValue(
			method = "renderLevel",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getEffectBlendFactor(Lnet/minecraft/core/Holder;F)F"))
	private float bloodlust$hideNausea(float strength) {
		return Bloodlust.modules().clearView.hides(Clutter.NAUSEA) ? 0 : strength;
	}

	@Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
	private void bloodlust$hideTotem(ItemStack stack, CallbackInfo info) {
		if (Bloodlust.modules().clearView.hides(Clutter.TOTEM)) {
			info.cancel();
		}
	}

	/** Works on the finished picture of the world, before anything flat is drawn on top. */
	@Inject(
			method = "render",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V", shift = At.Shift.AFTER))
	private void bloodlust$addEffects(DeltaTracker deltaTracker, boolean renderWorld, CallbackInfo info) {
		Bloodlust.modules().shaders.effect().ifPresent(this::bloodlust$applyEffect);
		Bloodlust.modules().motionBlur.effect().ifPresent(this::bloodlust$applyEffect);
	}

	/** Deprecated, but it is what the game itself still calls for its own effects. */
	@SuppressWarnings("deprecation")
	@Unique
	private void bloodlust$applyEffect(Identifier effect) {
		PostChain chain = minecraft.getShaderManager().getPostChain(effect, LevelTargetBundle.MAIN_TARGETS);

		if (chain != null) {
			chain.process(minecraft.getMainRenderTarget(), resourcePool);
		}
	}
}
