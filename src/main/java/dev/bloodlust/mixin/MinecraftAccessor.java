package dev.bloodlust.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets modules click the mouse buttons the same way the game does. */
@Mixin(Minecraft.class)
public interface MinecraftAccessor {
	@Invoker("startAttack")
	boolean bloodlust$attack();

	@Invoker("startUseItem")
	void bloodlust$use();

	@Accessor("missTime")
	void bloodlust$setMissTime(int ticks);
}
