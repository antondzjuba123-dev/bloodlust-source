package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
	@WrapOperation(
			method = "turnPlayer",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
	private void bloodlust$turnCamera(LocalPlayer player, double x, double y, Operation<Void> original) {
		double scale = Bloodlust.modules().zoom.turnScale();

		if (!Bloodlust.modules().freecam.turn(x * scale, y * scale)) {
			original.call(player, x * scale, y * scale);
		}
	}

	@Inject(
			method = "onScroll",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ScrollWheelHandler;onMouseScroll(DD)Lorg/joml/Vector2i;"),
			cancellable = true)
	private void bloodlust$zoomWithWheel(long window, double horizontal, double vertical, CallbackInfo info) {
		if (Bloodlust.modules().zoom.scroll(vertical)) {
			info.cancel();
		}
	}
}
