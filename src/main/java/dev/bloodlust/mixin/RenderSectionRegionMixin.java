package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The copy of the world that chunks are drawn from, on worker threads. Nothing else in the game uses it. */
@Mixin(RenderSectionRegion.class)
abstract class RenderSectionRegionMixin {
	@ModifyReturnValue(method = "getBlockState", at = @At("RETURN"))
	private BlockState bloodlust$xrayBlocks(BlockState state) {
		return Bloodlust.modules().xray.filter(state);
	}

	@ModifyReturnValue(method = "getFluidState", at = @At("RETURN"))
	private FluidState bloodlust$xrayFluids(FluidState fluid) {
		return Bloodlust.modules().xray.filter(fluid);
	}
}
