package dev.bloodlust.mixin;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.movement.MoveKeys;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
abstract class KeyboardInputMixin extends ClientInput {
	@Inject(method = "tick", at = @At("TAIL"))
	private void bloodlust$changeKeys(CallbackInfo info) {
		Input changed = Bloodlust.modules().movementKeys(keyPresses);

		if (!changed.equals(keyPresses)) {
			keyPresses = changed;
			moveVector = MoveKeys.direction(changed);
		}
	}
}
