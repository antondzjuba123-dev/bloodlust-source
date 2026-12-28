package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;

/** Runs your side of the game faster or slower: moving, mining, eating. Mobs and the world keep their own pace. */
public final class TimerModule extends Module {
	public final NumberSetting speed = add(new NumberSetting("speed", "Game speed", 1.5, 0.1, 5, 0.1, "x"));

	public TimerModule() {
		super("timer", "Timer", "Changes your game speed", Category.MOVEMENT, Icon.HOURGLASS);
	}

	/** How long a tick takes, in milliseconds. */
	public float apply(float millisPerTick) {
		return isActive() ? millisPerTick / speed.get().floatValue() : millisPerTick;
	}
}
