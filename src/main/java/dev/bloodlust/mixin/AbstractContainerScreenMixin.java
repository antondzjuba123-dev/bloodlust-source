package dev.bloodlust.mixin;

import dev.bloodlust.Bloodlust;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin {
	@Shadow
	@Final
	protected AbstractContainerMenu menu;

	@Shadow
	protected @Nullable Slot hoveredSlot;

	@Inject(method = "render", at = @At("TAIL"))
	private void bloodlust$sweep(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo info) {
		Bloodlust.modules().fastInventory.onHover(menu, hoveredSlot);
	}
}
