package dev.bloodlust.module.visuals;

import dev.bloodlust.setting.Labeled;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** What flies off when you hit somebody. */
public enum HitEffect implements Labeled {
	CRITS("Crits", ParticleTypes.CRIT, 0.4),
	HEARTS("Hearts", ParticleTypes.HEART, 0.1),
	SOULS("Souls", ParticleTypes.SOUL, 0.08),
	FLAMES("Flames", ParticleTypes.FLAME, 0.1),
	TOTEM("Totem", ParticleTypes.TOTEM_OF_UNDYING, 0.4),
	NOTES("Notes", ParticleTypes.NOTE, 1);

	final ParticleOptions particle;
	final double speed;
	private final String label;

	HitEffect(String label, ParticleOptions particle, double speed) {
		this.label = label;
		this.particle = particle;
		this.speed = speed;
	}

	@Override
	public String label() {
		return label;
	}
}
