package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.Clutter;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Without rain the game draws no rain or snow, makes no splashes and plays no rain sounds. */
@Mixin(WeatherEffectRenderer.class)
abstract class WeatherEffectRendererMixin {
	@ModifyExpressionValue(
			method = "extractRenderState",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getRainLevel(F)F"))
	private float bloodlust$hideRain(float rain, Level level) {
		return Bloodlust.modules().clearView.hides(Clutter.RAIN) ? 0 : Bloodlust.modules().customWeather.rainLevel(level, rain);
	}

	@ModifyExpressionValue(
			method = "tickRainParticles",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"))
	private float bloodlust$hideSplashes(float rain, ClientLevel level) {
		return Bloodlust.modules().clearView.hides(Clutter.RAIN) ? 0 : Bloodlust.modules().customWeather.rainLevel(level, rain);
	}

	@ModifyReturnValue(method = "getPrecipitationAt", at = @At("RETURN"))
	private Biome.Precipitation bloodlust$chooseWeather(Biome.Precipitation real, Level level, BlockPos pos) {
		return Bloodlust.modules().customWeather.precipitation(level, level.getChunkSource().hasChunk(
				SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())), real);
	}
}
