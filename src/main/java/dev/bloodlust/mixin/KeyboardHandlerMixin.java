package dev.bloodlust.mixin;

import dev.bloodlust.Bloodlust;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void bloodlust$onKey(long window, int action, KeyEvent event, CallbackInfo info) {
		if (action == GLFW.GLFW_PRESS && window == minecraft.getWindow().handle()
				&& minecraft.screen == null && minecraft.getOverlay() == null
				&& Bloodlust.onKeyPressed(minecraft, event.key())) {
			info.cancel();
		}
	}
}
