package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bloodlust.module.player.HotbarCycleModule;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.ScrollWheelHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
abstract class HotbarScrollMixin {
	@WrapOperation(
			method = "onScroll",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ScrollWheelHandler;getNextScrollWheelSelection(DII)I"))
	private int bloodlust$skipSlots(double scroll, int current, int size, Operation<Integer> original) {
		int next = original.call(scroll, current, size);
		return HotbarCycleModule.scroll(next, scroll > 0 ? -1 : 1);
	}
}
