package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

/** Chooses the weather you see, in deserts too. The real one carries on: rain still puts out fires. */
public final class CustomWeatherModule extends Module {
	public final ModeSetting<WeatherKind> kind = add(new ModeSetting<>("kind", "Weather", WeatherKind.SNOW));
	public final NumberSetting strength = add(new NumberSetting("strength", "Strength", 80, 10, 100, 10, "%"));

	public CustomWeatherModule() {
		super("custom_weather", "Custom Weather", "Choose rain, snow or sun", Category.VISUALS, Icon.RAIN);
		strength.showWhen(() -> kind.get() != WeatherKind.CLEAR);
	}

	/** Weather only makes sense where there is a sky. */
	public float rainLevel(Level level, float rain) {
		if (!isActive() || !level.dimensionType().hasSkyLight()) {
			return rain;
		}

		return kind.get() == WeatherKind.CLEAR ? 0 : strength.get().floatValue() / 100;
	}

	/** NONE stays if the game has not loaded that place yet, or in a dry biome while this is off. */
	public Biome.Precipitation precipitation(Level level, boolean loaded, Biome.Precipitation real) {
		if (!isActive() || !loaded || !level.dimensionType().hasSkyLight()) {
			return real;
		}

		return switch (kind.get()) {
			case CLEAR -> Biome.Precipitation.NONE;
			case RAIN -> Biome.Precipitation.RAIN;
			case SNOW -> Biome.Precipitation.SNOW;
		};
	}
}
