package dev.bloodlust.mixin;

import dev.bloodlust.Bloodlust;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.BundlePacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only looks at the packets. In your own world the server's end of the connection passes here too, and is left out. */
@Mixin(Connection.class)
abstract class ConnectionMixin {
	@Shadow
	@Final
	private PacketFlow receiving;

	@Inject(method = "sendPacket", at = @At("HEAD"))
	private void bloodlust$onSend(Packet<?> packet, @Nullable ChannelFutureListener listener, boolean flush, CallbackInfo info) {
		bloodlust$watch(packet, true);
	}

	@Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"))
	private void bloodlust$onReceive(ChannelHandlerContext context, Packet<?> packet, CallbackInfo info) {
		if (packet instanceof BundlePacket<?> bundle) {
			bundle.subPackets().forEach(part -> bloodlust$watch(part, false));
		} else {
			bloodlust$watch(packet, false);
		}
	}

	@Unique
	private void bloodlust$watch(Packet<?> packet, boolean outgoing) {
		if (receiving == PacketFlow.CLIENTBOUND) {
			Bloodlust.modules().onPacket(packet, outgoing);
		}
	}
}
