package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class PlayerMixin {
	@Inject(method = "travel", at = @At("HEAD"), cancellable = true)
	private void bloodlust$fly(Vec3 input, CallbackInfo info) {
		if ((Object) this instanceof LocalPlayer player && Bloodlust.modules().fly.travel(player)) {
			info.cancel();
		}
	}

	/** Jump means "climb" while flying, so it must not open an elytra as well. */
	@Inject(method = "tryToStartFallFlying", at = @At("HEAD"), cancellable = true)
	private void bloodlust$keepElytraClosed(CallbackInfoReturnable<Boolean> info) {
		if ((Object) this instanceof LocalPlayer && Bloodlust.modules().fly.isActive()) {
			info.setReturnValue(false);
		}
	}

	@ModifyExpressionValue(
			method = "maybeBackOffFromEdge",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isStayingOnGroundSurface()Z"))
	private boolean bloodlust$safeWalk(boolean staying) {
		return staying || (Object) this instanceof LocalPlayer && Bloodlust.modules().safeWalk.guardsEdges();
	}

	/** An edge is a drop of more than one step. Step must not turn a one block drop into "not an edge". */
	@ModifyExpressionValue(
			method = "maybeBackOffFromEdge",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;maxUpStep()F"))
	private float bloodlust$normalEdges(float height) {
		return (Object) this instanceof LocalPlayer player
				? (float) player.getAttributeValue(Attributes.STEP_HEIGHT)
				: height;
	}

	@Inject(method = "makeStuckInBlock", at = @At("HEAD"), cancellable = true)
	private void bloodlust$ignoreWebs(BlockState block, Vec3 slowdown, CallbackInfo info) {
		if ((Object) this instanceof LocalPlayer && Bloodlust.modules().noSlow.ignoresWebs()) {
			info.cancel();
		}
	}

	@ModifyReturnValue(method = "getBlockSpeedFactor", at = @At("RETURN"))
	private float bloodlust$ignoreSoulSand(float factor) {
		return (Object) this instanceof LocalPlayer && Bloodlust.modules().noSlow.ignoresGround()
				? Math.max(factor, 1)
				: factor;
	}

	@ModifyReturnValue(method = "isPushedByFluid", at = @At("RETURN"))
	private boolean bloodlust$ignoreCurrents(boolean pushed) {
		return pushed && !((Object) this instanceof LocalPlayer && Bloodlust.modules().noPush.ignoresCurrents());
	}

	// The methods below run on the integrated server as well, which checks all of this for itself.

	/** The game lets spectators through walls, and decides about that at the start of every tick. */
	@ModifyExpressionValue(
			method = "tick",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isSpectator()Z", ordinal = 0))
	private boolean bloodlust$phase(boolean spectator) {
		return spectator || Bloodlust.modules().phase.passesThrough((Player) (Object) this);
	}

	@ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
	private float bloodlust$lessHunger(float exhaustion) {
		return Bloodlust.modules().antiHunger.apply((Player) (Object) this, exhaustion);
	}

	@Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
	private void bloodlust$safeLanding(double distance, float multiplier, DamageSource source,
			CallbackInfoReturnable<Boolean> info) {
		if (Bloodlust.rulesOf((Player) (Object) this).noFallDamage()) {
			info.setReturnValue(false);
		}
	}

	@ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
	private float bloodlust$fastBreak(float speed) {
		return speed * Bloodlust.rulesOf((Player) (Object) this).miningFactor();
	}

	@ModifyReturnValue(method = "blockInteractionRange", at = @At("RETURN"))
	private double bloodlust$blockReach(double range) {
		return Math.max(range, Bloodlust.rulesOf((Player) (Object) this).blockReach());
	}

	@ModifyReturnValue(method = "entityInteractionRange", at = @At("RETURN"))
	private double bloodlust$mobReach(double range) {
		return Math.max(range, Bloodlust.rulesOf((Player) (Object) this).mobReach());
	}
}
