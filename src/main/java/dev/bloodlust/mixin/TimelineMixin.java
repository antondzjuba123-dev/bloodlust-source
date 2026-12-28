package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bloodlust.Bloodlust;
import net.minecraft.world.level.Level;
import net.minecraft.world.timeline.Timeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Sun, moon, sky colour and daylight all follow from this. The integrated server asks as well, and gets the real time. */
@Mixin(Timeline.class)
abstract class TimelineMixin {
	@ModifyReturnValue(method = "getTotalTicks", at = @At("RETURN"))
	private long bloodlust$skyTime(long time, Level level) {
		return level.isClientSide() ? Bloodlust.modules().skyTime.apply(time) : time;
	}
}
