package dev.bloodlust.module.combat;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.MultiSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Who may be targeted, and how to find them. Every combat module owns one, so each has its own settings.
 * Tamed pets and friends are never valid targets, and players marked as targets come first.
 */
public final class TargetRules {
	public final MultiSetting<TargetKind> kinds =
			new MultiSetting<>("targets", "Targets", TargetKind.class, EnumSet.of(TargetKind.HOSTILE));
	public final BooleanSetting needsSight = new BooleanSetting("line_of_sight", "Needs line of sight", true);
	public final BooleanSetting spareNamed = new BooleanSetting("spare_named", "Spare named mobs", true);

	public Optional<LivingEntity> find(LocalPlayer player, double range, TargetPriority priority) {
		return find(player, range, priority.order(player));
	}

	/** The valid target that comes first in this order. */
	public Optional<LivingEntity> find(LocalPlayer player, double range, Comparator<LivingEntity> order) {
		List<LivingEntity> candidates = new ArrayList<>();

		for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class,
				player.getBoundingBox().inflate(range + 1.0))) {
			if (isCandidate(player, entity, range)) {
				candidates.add(entity);
			}
		}

		candidates.sort(Comparator.<LivingEntity, Boolean>comparing(entity -> !Bloodlust.people().isTarget(entity))
				.thenComparing(order));

		// Looking past walls is by far the slowest check, so it waits until the order is known.
		for (LivingEntity entity : candidates) {
			if (isInSight(player, entity)) {
				return Optional.of(entity);
			}
		}

		return Optional.empty();
	}

	public boolean accepts(LocalPlayer player, LivingEntity entity, double range) {
		return isCandidate(player, entity, range) && isInSight(player, entity);
	}

	private boolean isInSight(LocalPlayer player, LivingEntity entity) {
		return !needsSight.get() || player.hasLineOfSight(entity);
	}

	/** Everything but the line of sight. */
	private boolean isCandidate(LocalPlayer player, LivingEntity entity, double range) {
		return entity != player
				&& entity.isAlive()
				&& entity.isAttackable()
				&& entity.level() == player.level()
				&& !isSpared(entity)
				&& TargetKind.of(entity).stream().anyMatch(kinds::isSelected)
				&& distance(player, entity) <= range;
	}

	/** From the eyes to the closest point of the hitbox, the same way the game measures attack reach. */
	public static double distance(LocalPlayer player, LivingEntity entity) {
		return Math.sqrt(entity.getBoundingBox().distanceToSqr(player.getEyePosition()));
	}

	private boolean isSpared(LivingEntity entity) {
		if (entity instanceof Player other) {
			return other.isSpectator() || other.isCreative() || Bloodlust.people().isFriend(other);
		}

		return entity instanceof OwnableEntity pet && pet.getOwnerReference() != null
				|| spareNamed.get() && entity instanceof Mob && entity.hasCustomName();
	}
}
