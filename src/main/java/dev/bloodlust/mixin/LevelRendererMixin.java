package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.WorldToScreen;
import dev.bloodlust.module.visuals.Clutter;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
	/** Labels on the HUD have to sit exactly on top of what is drawn here, view bobbing included. */
	@Inject(method = "renderLevel", at = @At("HEAD"))
	private void bloodlust$rememberView(GraphicsResourceAllocator allocator, DeltaTracker deltaTracker,
			boolean blockOutline, Camera camera, Matrix4f view, Matrix4f projection, Matrix4f cullingProjection,
			GpuBufferSlice fog, Vector4f fogColor, boolean sky, CallbackInfo info) {
		WorldToScreen.remember(camera.position(), view, projection);
	}

	/** Spectators can look out from inside solid blocks. The free camera needs the same treatment. */
	@ModifyExpressionValue(
			method = "renderLevel",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
	private boolean bloodlust$seeFromInsideBlocks(boolean spectator) {
		return spectator || Bloodlust.modules().freecam.isActive();
	}

	/** The game skips mobs in caves it has not drawn yet, so their outlines would be missing. */
	@ModifyExpressionValue(
			method = "extractVisibleEntities",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;isSectionCompiledAndVisible(Lnet/minecraft/core/BlockPos;)Z"))
	private boolean bloodlust$drawOutlinedMobs(boolean visible, @Local Entity entity) {
		return visible || Bloodlust.outlineColor(entity).isPresent();
	}

	@ModifyReturnValue(method = "doesMobEffectBlockSky", at = @At("RETURN"))
	private boolean bloodlust$keepSky(boolean blocked) {
		return blocked && !Bloodlust.modules().clearView.hides(Clutter.BLINDNESS);
	}
}
