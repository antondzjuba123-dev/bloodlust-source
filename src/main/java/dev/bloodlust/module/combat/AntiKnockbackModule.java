package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.world.phys.Vec3;

/** Takes only part of every push, or nothing at all. */
public final class AntiKnockbackModule extends Module {
	public final NumberSetting sideways = add(new NumberSetting("sideways", "Sideways push", 0, 0, 100, 5, "%"));
	public final NumberSetting upward = add(new NumberSetting("upward", "Upward push", 0, 0, 100, 5, "%"));
	public final BooleanSetting explosions = add(new BooleanSetting("explosions", "Explosions and wind charges", false));

	public AntiKnockbackModule() {
		super("anti_knockback", "Anti Knockback", "Hits don't push you around", Category.COMBAT, Icon.ANVIL);
		alsoKnownAs("Velocity");
	}

	/** A hit replaces the player's velocity. This stops part of the way between the old one and the new one. */
	public Vec3 softenHit(Vec3 current, Vec3 pushed) {
		return isActive() ? current.add(scale(pushed.subtract(current))) : pushed;
	}

	/** An explosion adds to the player's velocity. */
	public Vec3 softenExplosion(Vec3 push) {
		return isActive() && explosions.get() ? scale(push) : push;
	}

	private Vec3 scale(Vec3 push) {
		double flat = sideways.get() / 100;
		return push.multiply(flat, upward.get() / 100, flat);
	}
}
