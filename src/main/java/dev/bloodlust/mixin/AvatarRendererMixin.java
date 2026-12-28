package dev.bloodlust.mixin;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.ChinaHatLayer;
import dev.bloodlust.module.visuals.HeadpieceLayer;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
abstract class AvatarRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, AvatarRenderState, PlayerModel> {
	private AvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadowRadius) {
		super(context, model, shadowRadius);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void bloodlust$addHats(CallbackInfo callback) {
		addLayer(new ChinaHatLayer(this));
		addLayer(new HeadpieceLayer(this));
	}

	/** Switching the module on is enough, even with capes hidden in the game's skin options. */
	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
			at = @At("TAIL"))
	private void bloodlust$showCape(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo callback) {
		if (avatar instanceof LocalPlayer && Bloodlust.modules().cape.isActive()
				|| Bloodlust.modules().supporterCosmetics.givesCape(avatar)) {
			state.showCape = true;
		}
	}
}
