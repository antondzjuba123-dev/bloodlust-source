package dev.bloodlust.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets the interface hand the game shapes of its own, next to the rectangles and pictures the game has itself. */
@Mixin(GuiGraphics.class)
public interface GuiGraphicsAccessor {
	@Accessor("guiRenderState")
	GuiRenderState bloodlust$renderState();
}
