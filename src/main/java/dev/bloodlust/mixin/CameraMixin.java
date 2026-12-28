package dev.bloodlust.mixin;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.FreecamModule;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class CameraMixin {
	/** Whether the camera is outside the player, in which case the game draws the player too. */
	@Shadow
	private boolean detached;

	@Shadow
	protected abstract void setRotation(float yaw, float pitch);

	@Shadow
	protected abstract void setPosition(Vec3 position);

	@Inject(method = "setup", at = @At("TAIL"))
	private void bloodlust$freecam(Level level, Entity entity, boolean thirdPerson, boolean mirrored, float partialTick,
			CallbackInfo info) {
		FreecamModule freecam = Bloodlust.modules().freecam;

		if (freecam.isActive()) {
			detached = true;
			setRotation(freecam.yaw(), freecam.pitch());
			setPosition(freecam.position(partialTick));
		}
	}
}
