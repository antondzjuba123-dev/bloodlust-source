package dev.bloodlust.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets No Jump Delay clear the wait the game adds after each jump. */
@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
	@Accessor("noJumpDelay")
	void bloodlust$setNoJumpDelay(int ticks);
}
