package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemInHandRenderer.class)
abstract class ItemInHandRendererMixin {
	/** Draws each hand where the player wants it. The extra pose is dropped again so that the other hand is not moved. */
	@WrapOperation(
			method = "renderHandsWithItems",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"))
	private void bloodlust$moveHand(ItemInHandRenderer renderer, AbstractClientPlayer player, float partialTick, float pitch,
			InteractionHand hand, float swing, ItemStack stack, float equip, PoseStack pose, SubmitNodeCollector collector,
			int light, Operation<Void> original) {
		HumanoidArm side = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		pose.pushPose();
		Bloodlust.modules().viewModel.apply(pose, hand, side);

		if (player instanceof LocalPlayer local) {
			Bloodlust.modules().swingAnimation.blockPose(pose, local, hand, side);
		}

		original.call(renderer, player, partialTick, pitch, hand, swing, stack, equip, pose, collector, light);
		pose.popPose();
	}

	/** The two turns that make the hand lag behind when you look around. */
	@WrapWithCondition(
			method = "renderHandsWithItems",
			at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V"))
	private boolean bloodlust$keepHandStill(PoseStack pose, Quaternionfc rotation) {
		return !Bloodlust.modules().noBob.stopsSway();
	}
}
