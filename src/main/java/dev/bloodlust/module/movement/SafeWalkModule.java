package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;

/** Stops at edges like sneaking does, at full speed. Jumping still gets you over. */
public final class SafeWalkModule extends Module {
	private final FlyModule fly;

	public SafeWalkModule(FlyModule fly) {
		super("safe_walk", "Safe Walk", "Stops you at edges", Category.MOVEMENT, Icon.FENCE);
		this.fly = fly;
	}

	public boolean guardsEdges() {
		return isActive() && !fly.isActive();
	}
}
