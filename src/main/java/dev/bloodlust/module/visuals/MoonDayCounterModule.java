package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.MoonPhase;

/** A panel with the number of the day and the phase of the moon. */
public final class MoonDayCounterModule extends Module implements FactSource {
	private static final int TICKS_PER_DAY = 24000;
	private static final int TICKS_PER_SECOND = 20;

	public final BooleanSetting phaseName = add(new BooleanSetting("phase_name", "Show phase name", true));
	public final BooleanSetting untilNext = add(new BooleanSetting("until_next", "Show time until next phase", true));

	public MoonDayCounterModule() {
		super("moon_day_counter", "Moon and Day Counter", "Day number and moon phase", Category.VISUALS, Icon.CLOCK);
		alsoKnownAs("DayCounter", "MoonPhase", "DaysPlayed");
	}

	@Override
	public List<Fact> facts() {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;

		if (player == null || !(minecraft.level instanceof ClientLevel level)) {
			return List.of();
		}

		long time = level.getDayTime();
		List<Fact> facts = new ArrayList<>();
		facts.add(new Fact("Day", Long.toString(time / TICKS_PER_DAY + 1)));

		// Worlds without a sky, such as the Nether, have no moon to look at.
		if (level.dimensionType().hasSkyLight()) {
			MoonPhase phase = level.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, player.position());
			facts.add(new Fact("Moon", phaseName.get() ? describe(phase) : "Phase " + (phase.index() + 1) + " of " + MoonPhase.COUNT));

			if (untilNext.get()) {
				int seconds = (int) ((TICKS_PER_DAY - time % TICKS_PER_DAY) / TICKS_PER_SECOND);
				facts.add(new Fact("Next phase in", String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)));
			}
		}

		return facts;
	}

	/** "Waning crescent" for the phase with that name. */
	private static String describe(MoonPhase phase) {
		String name = phase.getSerializedName().replace('_', ' ');
		return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
	}
}
