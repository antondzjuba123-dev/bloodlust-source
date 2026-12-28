package dev.bloodlust.mixin;

import dev.bloodlust.Bloodlust;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientLanguage.class)
abstract class ClientLanguageMixin {
	/** Everything the game writes on the screen from a text component goes through here on its way to the font. */
	@ModifyVariable(method = "getVisualOrder", at = @At("HEAD"), argsOnly = true)
	private FormattedText bloodlust$hideName(FormattedText text) {
		return Bloodlust.modules().nameProtect.protect(text);
	}
}
