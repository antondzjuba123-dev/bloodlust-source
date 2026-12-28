package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.bloodlust.module.online.ChatPipeline;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ChatComponent.class)
abstract class ChatComponentMixin {
	/** Every line that reaches the chat window passes here: player messages, server messages and our own. */
	@WrapMethod(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V")
	private void bloodlust$passLine(Component line, @Nullable MessageSignature signature, @Nullable GuiMessageTag tag,
			Operation<Void> original) {
		original.call(ChatPipeline.process(line, tag, (ChatComponent) (Object) this), signature, tag);
	}
}
