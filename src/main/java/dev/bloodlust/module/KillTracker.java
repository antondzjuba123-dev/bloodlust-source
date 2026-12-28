package dev.bloodlust.module;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;

/** Notices when somebody dies shortly after you hit them. Arrows and traps don't count. */
public final class KillTracker {
	private static final int TICKS_TO_DIE = 100;

	/** Everybody who was hit, with the tick until which their death counts. */
	private final Map<LivingEntity, Integer> hits = new HashMap<>();
	private List<LivingEntity> justDied = List.of();
	private int now;

	void onAttack(Entity target) {
		if (target instanceof LivingEntity living && !(target instanceof ArmorStand)) {
			hits.put(living, now + TICKS_TO_DIE);
		}
	}

	void tick(boolean inWorld) {
		now++;

		if (!inWorld) {
			hits.clear();
			justDied = List.of();
			return;
		}

		justDied = hits.keySet().stream().filter(LivingEntity::isDeadOrDying).toList();
		justDied.forEach(hits::remove);
		hits.values().removeIf(deadline -> deadline < now);
	}

	/** Whoever died in this tick. */
	public List<LivingEntity> justDied() {
		return justDied;
	}
}
