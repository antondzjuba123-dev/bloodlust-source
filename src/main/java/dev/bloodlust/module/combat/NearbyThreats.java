package dev.bloodlust.module.combat;

import dev.bloodlust.Bloodlust;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** Finds whatever could hurt the player: hostile mobs and other players, but never friends. */
final class NearbyThreats {
	private NearbyThreats() {
	}

	/** The closest threat within this many blocks. */
	static Optional<LivingEntity> nearest(LocalPlayer player, double range) {
		return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
				entity -> isThreat(player, entity)).stream()
				.filter(entity -> entity.distanceToSqr(player) <= range * range)
				.min(Comparator.comparingDouble(entity -> entity.distanceToSqr(player)));
	}

	private static boolean isThreat(LocalPlayer player, LivingEntity entity) {
		if (entity == player || !entity.isAlive()) {
			return false;
		}

		if (entity instanceof Player other) {
			return !other.isSpectator() && !other.isCreative() && !Bloodlust.people().isFriend(other);
		}

		return entity instanceof Enemy;
	}
}
