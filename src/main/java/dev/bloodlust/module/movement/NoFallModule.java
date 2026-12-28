package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.SharedValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/** Ignores falls. The integrated server deals the damage, so it has to know as well. */
public final class NoFallModule extends Module {
	private final SharedValue damage = new SharedValue();

	public NoFallModule() {
		super("no_fall", "No Fall", "No damage from falling", Category.MOVEMENT, Icon.FALL);
	}

	/** Safe to call from any thread. */
	public boolean blocksFallDamage(Player player) {
		return damage.get(player, 1) == 0;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		damage.set(player, 0);
	}

	@Override
	protected void onDeactivate() {
		damage.clear();
	}
}
