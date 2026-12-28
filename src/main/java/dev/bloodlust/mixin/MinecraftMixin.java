package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.world.BuildAssistModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@Shadow
	public @Nullable LocalPlayer player;

	@Inject(method = "tick", at = @At("TAIL"))
	private void bloodlust$tickModules(CallbackInfo info) {
		Bloodlust.onClientTick((Minecraft) (Object) this);
	}

	@ModifyReturnValue(method = "shouldEntityAppearGlowing", at = @At("RETURN"))
	private boolean bloodlust$outlineEntities(boolean glowing, Entity entity) {
		return glowing || Bloodlust.outlineColor(entity).isPresent();
	}

	@ModifyExpressionValue(method = "startUseItem", at = @At(value = "CONSTANT", args = "intValue=4"))
	private int bloodlust$fastPlace(int ticks) {
		return player == null ? ticks : Bloodlust.modules().fastPlace.ticksBetweenUses(player, ticks);
	}

	/** The game stops eating as soon as the use button is up, which it always is when a module does the eating. */
	@WrapWithCondition(
			method = "handleKeybinds",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;releaseUsingItem(Lnet/minecraft/world/entity/player/Player;)V"))
	private boolean bloodlust$keepEating(MultiPlayerGameMode gameMode, Player player) {
		return !Bloodlust.modules().holdsUseButton();
	}

	@WrapOperation(
			method = "startUseItem",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItemOn(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
	private InteractionResult bloodlust$continueRow(MultiPlayerGameMode gameMode, LocalPlayer player, InteractionHand hand,
			BlockHitResult hit, Operation<InteractionResult> original) {
		BlockPos spot = BuildAssistModule.spotFor(player, hit);
		Item used = player.getItemInHand(hand).getItem();
		InteractionResult result = original.call(gameMode, player, hand, hit);

		if (result.consumesAction()) {
			Bloodlust.modules().buildAssist.onPlaced(player, spot, hit.getDirection(), used);
		}

		return result;
	}

	/** Runs every tick, and stops the mining whenever the button is up or points at something else. */
	@Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
	private void bloodlust$keepMining(boolean mining, CallbackInfo info) {
		if (Bloodlust.modules().holdsAttackButton()) {
			info.cancel();
		}
	}

	// With the camera away from the player, clicks would hit things that are not on screen.

	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void bloodlust$noAttackInFreecam(CallbackInfoReturnable<Boolean> info) {
		if (Bloodlust.modules().freecam.isActive() || Bloodlust.modules().hitSelect.ignoresClick()) {
			info.setReturnValue(false);
		}
	}

	@ModifyVariable(method = "continueAttack", at = @At("HEAD"), argsOnly = true)
	private boolean bloodlust$noMiningInFreecam(boolean mining) {
		return mining && !Bloodlust.modules().freecam.isActive();
	}

	@Inject(method = {"startUseItem", "pickBlock"}, at = @At("HEAD"), cancellable = true)
	private void bloodlust$noUseInFreecam(CallbackInfo info) {
		if (Bloodlust.modules().freecam.isActive()) {
			info.cancel();
		}
	}
}
