package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** A panel with how smoothly the game runs. */
public final class PerformanceMonitorModule extends Module implements FactSource {
	private static final int FRAMES = 300;
	/** The slowest frame out of this many tells more about stutters than the average does. */
	private static final int SLOW_SHARE = 100;
	private static final int TICKS_BETWEEN_UPDATES = 10;
	private static final double NANOS_PER_MILLI = 1_000_000;
	private static final long BYTES_PER_MEGABYTE = 1024 * 1024;

	private final BooleanSetting memory = add(new BooleanSetting("memory", "Memory", true));
	private final BooleanSetting entities = add(new BooleanSetting("entities", "Mobs and items around you", true));

	/** How long the latest frames took, in nanoseconds. The oldest one is overwritten first. */
	private final long[] frames = new long[FRAMES];
	private int measured;
	private long lastFrame;
	private int ticks;
	private List<Fact> facts = List.of();

	public PerformanceMonitorModule() {
		super("performance_monitor", "Performance Monitor", "Frame times and memory", Category.VISUALS, Icon.GAUGE);
		alsoKnownAs("Memory Usage", "Frame Time", "Benchmark");
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		measured = 0;
		lastFrame = 0;
		ticks = 0;
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		long now = System.nanoTime();

		if (lastFrame != 0) {
			frames[measured++ % FRAMES] = now - lastFrame;
		}

		lastFrame = now;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (ticks++ % TICKS_BETWEEN_UPDATES == 0) {
			facts = measure();
		}
	}

	private List<Fact> measure() {
		Minecraft minecraft = Minecraft.getInstance();
		List<Fact> result = new ArrayList<>();
		result.add(new Fact("FPS", Integer.toString(minecraft.getFps())));
		long[] sorted = Arrays.copyOf(frames, Math.min(measured, FRAMES));

		if (sorted.length > 0) {
			Arrays.sort(sorted);
			int slow = Math.ceilDiv(sorted.length, SLOW_SHARE);
			result.add(new Fact("Average frame", describe(Arrays.stream(sorted).average().orElse(0))));
			result.add(new Fact("Slowest 1%",
					describe(Arrays.stream(sorted, sorted.length - slow, sorted.length).average().orElse(0))));
		}

		if (memory.get()) {
			Runtime runtime = Runtime.getRuntime();
			long used = (runtime.totalMemory() - runtime.freeMemory()) / BYTES_PER_MEGABYTE;
			result.add(new Fact("Memory", used + " of " + runtime.maxMemory() / BYTES_PER_MEGABYTE + " MB"));
		}

		if (entities.get() && minecraft.level != null) {
			result.add(new Fact("Mobs and items", Integer.toString(minecraft.level.getEntityCount())));
		}

		return result;
	}

	private static String describe(double nanos) {
		return String.format(Locale.ROOT, "%.1f ms", nanos / NANOS_PER_MILLI);
	}

	@Override
	public List<Fact> facts() {
		return facts;
	}
}
