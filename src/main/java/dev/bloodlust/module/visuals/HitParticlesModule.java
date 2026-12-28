package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

/** Adds particles to every hit. Only you see them. */
public final class HitParticlesModule extends Module {
	public final ModeSetting<HitEffect> effect = add(new ModeSetting<>("effect", "Particles", HitEffect.CRITS));
	public final NumberSetting amount = add(new NumberSetting("amount", "Amount", 10, 1, 40, 1, ""));

	public HitParticlesModule() {
		super("hit_particles", "Hit Particles", "More effects when you hit", Category.VISUALS, Icon.PARTY);
	}

	public void afterAttack(LocalPlayer player, Entity target) {
		if (!isActive()) {
			return;
		}

		RandomSource random = player.getRandom();
		double speed = effect.get().speed;

		for (int i = 0; i < amount.get(); i++) {
			player.level().addParticle(effect.get().particle, target.getRandomX(0.6), target.getRandomY(), target.getRandomZ(0.6),
					(random.nextDouble() - 0.5) * 2 * speed, random.nextDouble() * speed,
					(random.nextDouble() - 0.5) * 2 * speed);
		}
	}
}
