package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.SharedValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Flies through blocks. The server checks walls for itself, so this works in your own worlds only. It needs Fly, and
 * switches that on, because without it you would fall through the ground.
 */
public final class PhaseModule extends Module {
	private final FlyModule fly;
	private final SharedValue passing = new SharedValue();

	public PhaseModule(FlyModule fly) {
		super("phase", "Phase", "Fly through walls, own worlds", Category.MOVEMENT, Icon.DOOR);
		this.fly = fly;
	}

	/** Safe to call from any thread. */
	public boolean passesThrough(Player player) {
		return passing.get(player, 0) == 1;
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		fly.setEnabled(true);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (fly.isActive()) {
			passing.set(player, 1);
		} else {
			passing.clear();
		}
	}

	@Override
	protected void onDeactivate() {
		passing.clear();
	}
}
