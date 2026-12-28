package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import java.util.Locale;
import net.minecraft.client.Minecraft;

/** Says so on screen when the server stops answering or can't keep up, so you know why nothing works. */
public final class LagDetectorModule extends Module {
	public final NumberSetting silence = add(new NumberSetting("silence", "Warn without an answer for", 2, 1.5, 10, 0.5,
			" seconds"));
	public final NumberSetting speed = add(new NumberSetting("speed", "Warn when slower than", 15, 5, 19, 1, " of 20 TPS"));

	private final ServerClock clock;

	public LagDetectorModule(ServerClock clock) {
		super("lag_detector", "Lag Detector", "Tells you when it lags", Category.ONLINE, Icon.LAG);
		this.clock = clock;
	}

	/** Empty if everything is fine. Your own world stops answering whenever you pause, so it is left out. */
	public String message() {
		if (!isActive() || Minecraft.getInstance().hasSingleplayerServer()) {
			return "";
		}

		if (clock.silence() >= silence.get()) {
			return String.format(Locale.ROOT, "No answer from the server for %.1f s", clock.silence());
		}

		return clock.ticksPerSecond() < speed.get()
				? String.format(Locale.ROOT, "The server is slow: %.1f of 20 TPS", clock.ticksPerSecond())
				: "";
	}
}
