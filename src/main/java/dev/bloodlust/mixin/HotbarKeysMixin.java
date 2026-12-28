package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bloodlust.module.player.HotbarCycleModule;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class HotbarKeysMixin {
	@WrapOperation(
			method = "handleKeybinds",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"))
	private void bloodlust$limitNumberKeys(Inventory inventory, int slot, Operation<Void> original) {
		if (HotbarCycleModule.allowsKey(slot)) {
			original.call(inventory, slot);
		}
	}
}
