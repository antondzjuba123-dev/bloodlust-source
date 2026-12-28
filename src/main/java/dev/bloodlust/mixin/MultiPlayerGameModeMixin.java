package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	protected abstract void ensureHasSentCarriedItem();

	@Inject(method = {"startDestroyBlock", "continueDestroyBlock"}, at = @At("HEAD"))
	private void bloodlust$autoTool(BlockPos pos, Direction side, CallbackInfoReturnable<Boolean> info) {
		if (Bloodlust.modules().autoTool.prepare(minecraft.player, pos)) {
			ensureHasSentCarriedItem(); // The server has to know the tool before it hears about the block.
		}
	}

	/** The block is still there at this point, so it is possible to tell what it was. */
	@Inject(method = "destroyBlock", at = @At("HEAD"))
	private void bloodlust$veinMiner(BlockPos pos, CallbackInfoReturnable<Boolean> info) {
		if (minecraft.player != null) {
			Bloodlust.modules().veinMiner.onBlockBroken(minecraft.player, pos);
		}
	}

	@Inject(method = "attack", at = @At("HEAD"))
	private void bloodlust$beforeAttack(Player player, Entity target, CallbackInfo info) {
		if (player instanceof LocalPlayer local) {
			Bloodlust.modules().beforeAttack(local, target);
		}
	}

	@Inject(method = "attack", at = @At("TAIL"))
	private void bloodlust$afterAttack(Player player, Entity target, CallbackInfo info) {
		if (player instanceof LocalPlayer local) {
			Bloodlust.modules().afterAttack(local, target);
		}
	}

	@ModifyExpressionValue(
			method = "continueDestroyBlock",
			at = @At(value = "FIELD", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;destroyDelay:I", opcode = Opcodes.GETFIELD, ordinal = 0))
	private int bloodlust$noPauseBetweenBlocks(int delay) {
		return Bloodlust.modules().fastBreak.pauseAfterBlock(minecraft.player, delay);
	}
}
