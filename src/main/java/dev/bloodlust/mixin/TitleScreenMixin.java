package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bloodlust.gui.TitleArt;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
abstract class TitleScreenMixin {
	/** The game's own version of this is empty, and it runs after the panorama and before the buttons. */
	@Inject(method = "renderBackground", at = @At("HEAD"))
	private void bloodlust$shade(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo info) {
		TitleArt.shade(graphics);
	}

	@WrapOperation(
			method = "render",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/LogoRenderer;renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IF)V"))
	private void bloodlust$corner(LogoRenderer renderer, GuiGraphics graphics, int width, float alpha, Operation<Void> original) {
		TitleArt.corner(graphics, alpha);
	}

	/** The yellow splash text belongs to the game's logo, which is not there. */
	@WrapOperation(
			method = "render",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/SplashRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;ILnet/minecraft/client/gui/Font;F)V"))
	private void bloodlust$noSplash(SplashRenderer splash, GuiGraphics graphics, int width, Font font, float alpha,
			Operation<Void> original) {
	}
}
