package dev.bloodlust.module.combat;

import dev.bloodlust.module.Aiming;
import dev.bloodlust.setting.Labeled;
import java.util.Comparator;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;

public enum TargetPriority implements Labeled {
	NEAREST("Nearest"),
	WEAKEST("Lowest health"),
	CROSSHAIR("Closest to crosshair"),
	SMART("Smart");

	/** For the smart choice: this much health, or this many degrees to turn, count as much as one block of distance. */
	private static final double HEALTH_PER_BLOCK = 5;
	private static final double DEGREES_PER_BLOCK = 45;

	private final String label;

	TargetPriority(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}

	Comparator<LivingEntity> order(LocalPlayer player) {
		Comparator<LivingEntity> byDistance = Comparator.comparingDouble(entity -> TargetRules.distance(player, entity));

		return switch (this) {
			case NEAREST -> byDistance;
			case WEAKEST -> Comparator.comparingDouble(LivingEntity::getHealth).thenComparing(byDistance);
			case CROSSHAIR -> Comparator.comparingDouble(entity -> Aiming.angleTo(player, entity));
			case SMART -> Comparator.comparingDouble(entity -> TargetRules.distance(player, entity)
					+ (entity.getHealth() + entity.getAbsorptionAmount()) / HEALTH_PER_BLOCK
					+ Aiming.angleTo(player, entity) / DEGREES_PER_BLOCK);
		};
	}
}
