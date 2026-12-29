package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Util;

/** A panel with a clock that starts when you switch it on, and can count down instead. */
public final class StopwatchModule extends Module implements FactSource {
	private static final long MILLIS_PER_MINUTE = 60_000;

	public final BooleanSetting countDown = add(new BooleanSetting("count_down", "Count down", false));
	public final NumberSetting minutes = add(new NumberSetting("minutes", "Minutes", 5, 1, 60, 1, " min"));

	private long started;
	private boolean announced;

	public StopwatchModule() {
		super("stopwatch", "Stopwatch", "Times what you do", Category.VISUALS, Icon.TIMER);
		alsoKnownAs("Countdown", "Clock");
		minutes.showWhen(countDown::get);
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		started = Util.getMillis();
		announced = false;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (!countDown.get() || left() > 0) {
			announced = false;
		} else if (!announced) {
			announced = true;
			Bloodlust.toasts().warn("Time is up", minutes.display() + " have passed");
		}
	}

	private long left() {
		return minutes.get().longValue() * MILLIS_PER_MINUTE - (Util.getMillis() - started);
	}

	@Override
	public List<Fact> facts() {
		return List.of(countDown.get() ? new Fact("Left", format(Math.max(0, left())))
				: new Fact("Time", format(Util.getMillis() - started)));
	}

	private static String format(long millis) {
		long seconds = millis / 1000;
		String rest = String.format(Locale.ROOT, "%02d:%02d.%d", seconds / 60 % 60, seconds % 60, millis / 100 % 10);
		return seconds < 3600 ? rest : seconds / 3600 + ":" + rest;
	}
}
