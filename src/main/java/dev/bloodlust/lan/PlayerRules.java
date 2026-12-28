package dev.bloodlust.lan;

import dev.bloodlust.Bloodlust;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * What the server has to know about one player's modules, because it checks these things for itself. Guests in a LAN
 * world send this to a host who has Bloodlust. A reach of 0 means the normal reach.
 */
public record PlayerRules(float miningFactor, double blockReach, double mobReach, boolean noFallDamage)
		implements CustomPacketPayload {
	public static final PlayerRules NORMAL = new PlayerRules(1, 0, 0, false);
	public static final Type<PlayerRules> TYPE = new Type<>(Bloodlust.id("player_rules"));
	public static final StreamCodec<ByteBuf, PlayerRules> CODEC = StreamCodec.composite(
			ByteBufCodecs.FLOAT, PlayerRules::miningFactor,
			ByteBufCodecs.DOUBLE, PlayerRules::blockReach,
			ByteBufCodecs.DOUBLE, PlayerRules::mobReach,
			ByteBufCodecs.BOOL, PlayerRules::noFallDamage,
			PlayerRules::new);

	// The highest values the menu allows.
	private static final float MAX_MINING_FACTOR = 10;
	private static final double MAX_BLOCK_REACH = 12;
	private static final double MAX_MOB_REACH = 8;

	/** The same rules within what the menu allows. The host uses this, as a guest could send anything. */
	public PlayerRules limited() {
		return new PlayerRules((float) limit(miningFactor, 1, MAX_MINING_FACTOR), limit(blockReach, 0, MAX_BLOCK_REACH),
				limit(mobReach, 0, MAX_MOB_REACH), noFallDamage);
	}

	private static double limit(double value, double min, double max) {
		return Double.isNaN(value) ? min : Math.clamp(value, min, max);
	}

	@Override
	public Type<PlayerRules> type() {
		return TYPE;
	}
}
