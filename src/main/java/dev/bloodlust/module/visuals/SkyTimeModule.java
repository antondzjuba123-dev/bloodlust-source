package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.ModeSetting;

/** Holds the sky and its light at one time of day. Only on your screen: mobs and beds go by the real time. */
public final class SkyTimeModule extends Module {
	private static final int TICKS_PER_DAY = 24000;

	public final ModeSetting<SkyMoment> moment = add(new ModeSetting<>("moment", "Time", SkyMoment.NOON));

	public SkyTimeModule() {
		super("sky_time", "Sky Time", "Choose the time of day", Category.VISUALS, Icon.CLOCK);
		alsoKnownAs("TimeChanger");
	}

	/** The day stays the same, so the moon keeps its phase. */
	public long apply(long time) {
		return isActive() ? Math.floorDiv(time, TICKS_PER_DAY) * TICKS_PER_DAY + moment.get().ticks : time;
	}
}
