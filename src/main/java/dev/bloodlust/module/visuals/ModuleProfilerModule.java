package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.player.LocalPlayer;

/** A panel with the modules that take the most time, measured over a second. */
public final class ModuleProfilerModule extends Module implements FactSource {
	private static final int TICKS_PER_SECOND = 20;
	private static final double NANOS_PER_MILLI = 1_000_000;

	private final NumberSetting rows = add(new NumberSetting("rows", "Modules in the list", 6, 3, 15, 1, ""));

	private final Map<Module, Long> spent = new HashMap<>();
	private int ticks;
	private List<Fact> facts = List.of();

	public ModuleProfilerModule() {
		super("module_profiler", "Module Profiler", "Finds slow modules", Category.VISUALS, Icon.CPU);
		alsoKnownAs("Profiler");
	}

	/** A module ran for this long. */
	public void record(Module module, long nanos) {
		if (isActive()) {
			spent.merge(module, nanos, Long::sum);
		}
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		spent.clear();
		facts = List.of();
		ticks = 0;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (++ticks % TICKS_PER_SECOND == 0) {
			facts = summarise();
			spent.clear();
		}
	}

	private List<Fact> summarise() {
		List<Fact> result = new ArrayList<>();
		result.add(new Fact("All together", describe(spent.values().stream().mapToLong(Long::longValue).sum())));
		spent.entrySet().stream().sorted(Map.Entry.<Module, Long>comparingByValue().reversed()).limit(rows.get().longValue())
				.forEach(entry -> result.add(new Fact(entry.getKey().name(), describe(entry.getValue()))));
		return result;
	}

	private static String describe(long nanos) {
		return String.format(Locale.ROOT, "%.2f ms per second", nanos / NANOS_PER_MILLI);
	}

	@Override
	public List<Fact> facts() {
		return facts;
	}
}
