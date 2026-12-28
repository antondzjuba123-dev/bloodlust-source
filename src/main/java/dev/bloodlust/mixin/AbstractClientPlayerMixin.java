package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractClientPlayer.class)
abstract class AbstractClientPlayerMixin {
	@ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
	private PlayerSkin bloodlust$addCape(PlayerSkin skin) {
		AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
		PlayerSkin dressed = Bloodlust.modules().supporterCosmetics.apply(player, skin);
		return player instanceof LocalPlayer ? Bloodlust.modules().cape.apply(dressed) : dressed;
	}
}
