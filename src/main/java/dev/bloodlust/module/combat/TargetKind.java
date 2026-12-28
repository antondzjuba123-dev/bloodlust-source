package dev.bloodlust.module.combat;

import dev.bloodlust.setting.Labeled;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** The groups of creatures a module can be told to look at. */
public enum TargetKind implements Labeled {
	HOSTILE("Hostile", 0xFFFF6B81),
	NEUTRAL("Neutral", 0xFFFFB454),
	PASSIVE("Passive", 0xFF7BE495),
	PLAYERS("Players", 0xFFB98CFF);

	private static final Set<TargetKind> PROVOKED = Set.of(HOSTILE, NEUTRAL);

	private final String label;
	private final int color;

	TargetKind(String label, int color) {
		this.label = label;
		this.color = color;
	}

	@Override
	public String label() {
		return label;
	}

	/** The colour for outlines and lines, as ARGB. */
	public int color() {
		return color;
	}

	/** The groups a creature belongs to. Empty for armour stands and the like. */
	public static Set<TargetKind> of(LivingEntity entity) {
		if (entity instanceof Player) {
			return Set.of(PLAYERS);
		}

		if (!(entity instanceof Mob)) {
			return Set.of();
		}

		if (entity instanceof NeutralMob) {
			// An enderman or zombified piglin that is already attacking counts as hostile as well.
			return entity instanceof Enemy && ((Mob) entity).isAggressive() ? PROVOKED : Set.of(NEUTRAL);
		}

		return Set.of(entity instanceof Enemy ? HOSTILE : PASSIVE);
	}
}
