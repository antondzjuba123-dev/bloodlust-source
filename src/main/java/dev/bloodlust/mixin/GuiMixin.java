package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.Clutter;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "render", at = @At("TAIL"))
	private void bloodlust$renderHud(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo info) {
		Bloodlust.onHudRender(minecraft, graphics, deltaTracker.getGameTimeDeltaPartialTick(true));
	}

	/** The carved pumpkin and the frost of powder snow. */
	@WrapWithCondition(
			method = "renderCameraOverlays",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderTextureOverlay(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/Identifier;F)V"))
	private boolean bloodlust$hideOverlays(Gui gui, GuiGraphics graphics, Identifier texture, float alpha) {
		return !Bloodlust.modules().clearView.hides(Clutter.OVERLAYS);
	}

	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void bloodlust$replaceCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo info) {
		if (Bloodlust.modules().crosshair.replacesCrosshair()) {
			info.cancel();
		}
	}

	@Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
	private void bloodlust$hideScoreboard(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo info) {
		if (Bloodlust.modules().clearView.hides(Clutter.SCOREBOARD)) {
			info.cancel();
		}
	}

	@ModifyExpressionValue(
			method = "renderCameraOverlays",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getEffectBlendFactor(Lnet/minecraft/core/Holder;F)F"))
	private float bloodlust$hideNausea(float strength) {
		return Bloodlust.modules().clearView.hides(Clutter.NAUSEA) ? 0 : strength;
	}
}
