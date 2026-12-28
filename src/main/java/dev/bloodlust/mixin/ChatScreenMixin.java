package dev.bloodlust.mixin;

import dev.bloodlust.Bloodlust;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
abstract class ChatScreenMixin {
	/** The arrow keys bring back commands as well, just like messages. */
	@Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
	private void bloodlust$runCommand(String line, boolean remember, CallbackInfo info) {
		if (Bloodlust.commands().handle(line) || Bloodlust.modules().commandAliases.handle(line)) {
			if (remember) {
				Minecraft.getInstance().gui.getChat().addRecentChat(line.strip());
			}

			info.cancel();
		}
	}
}
