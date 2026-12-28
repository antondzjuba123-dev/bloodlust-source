package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

/** Takes a crystal away the moment you hit it, so that you can place the next one without waiting for the server. */
public final class CrystalOptimizerModule extends Module {
	public CrystalOptimizerModule() {
		super("crystal_optimizer", "Crystal Optimizer", "Crystals vanish when hit", Category.COMBAT, Icon.CRYSTAL);
	}

	public void afterAttack(Entity target) {
		if (isActive() && target instanceof EndCrystal) {
			target.remove(RemovalReason.KILLED);
		}
	}
}
