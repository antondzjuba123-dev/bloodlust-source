package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bloodlust.Bloodlust;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
	@WrapOperation(
			method = "handleSetEntityMotion",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;lerpMotion(Lnet/minecraft/world/phys/Vec3;)V"))
	private void bloodlust$softenHit(Entity entity, Vec3 motion, Operation<Void> original) {
		original.call(entity, entity instanceof LocalPlayer
				? Bloodlust.modules().antiKnockback.softenHit(entity.getDeltaMovement(), motion)
				: motion);
	}

	@ModifyExpressionValue(
			method = "handleExplosion",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ClientboundExplodePacket;playerKnockback()Ljava/util/Optional;"))
	private Optional<Vec3> bloodlust$softenExplosion(Optional<Vec3> push) {
		return push.map(Bloodlust.modules().antiKnockback::softenExplosion);
	}

	@WrapOperation(
			method = "handleMovePlayer",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;setValuesFromPositionPacket(Lnet/minecraft/world/entity/PositionMoveRotation;Ljava/util/Set;Lnet/minecraft/world/entity/Entity;Z)Z"))
	private boolean bloodlust$keepView(PositionMoveRotation change, Set<Relative> relatives, Entity entity, boolean smooth,
			Operation<Boolean> original) {
		float yaw = entity.getYRot();
		float pitch = entity.getXRot();
		boolean result = original.call(change, relatives, entity, smooth);

		if (Bloodlust.modules().noRotate.isActive()) {
			entity.setYRot(yaw);
			entity.setXRot(pitch);
			entity.yRotO = yaw;
			entity.xRotO = pitch;
		}

		return result;
	}

	@ModifyVariable(method = "sendChat", at = @At("HEAD"), argsOnly = true)
	private String bloodlust$signMessage(String message) {
		return Bloodlust.modules().chatSuffix.apply(message);
	}

	// The game handles these on its own thread and leaves early on any other, so the end is only reached once.

	@Inject(method = "handleSetTime", at = @At("TAIL"))
	private void bloodlust$measureSpeed(ClientboundSetTimePacket packet, CallbackInfo info) {
		Bloodlust.modules().serverClock.onTime(packet.gameTime());
	}

	@Inject(method = "handleLogin", at = @At("TAIL"))
	private void bloodlust$startMeasuring(ClientboundLoginPacket packet, CallbackInfo info) {
		Bloodlust.modules().serverClock.reset();
	}

	@Inject(method = "setTitleText", at = @At("TAIL"))
	private void bloodlust$readTitle(ClientboundSetTitleTextPacket packet, CallbackInfo info) {
		Bloodlust.modules().onGameText(packet.text().getString());
	}

	/** Entity event 35 is a totem of undying going off. */
	@Inject(method = "handleEntityEvent", at = @At("TAIL"))
	private void bloodlust$countTotemPop(ClientboundEntityEventPacket packet, CallbackInfo info) {
		Minecraft minecraft = Minecraft.getInstance();

		if (packet.getEventId() == 35 && minecraft.level != null
				&& packet.getEntity(minecraft.level) instanceof Player popped) {
			Bloodlust.modules().totemPopCounter.onTotemPop(popped);
		}
	}
}
