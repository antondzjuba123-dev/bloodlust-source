package dev.bloodlust.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Locale;

/** A number with a range, shown as a slider. */
public final class NumberSetting extends Setting<Double> {
	private final double min;
	private final double max;
	private final double step;
	private final String unit;

	public NumberSetting(String id, String name, double defaultValue, double min, double max, double step, String unit) {
		super(id, name, defaultValue);
		this.min = min;
		this.max = max;
		this.step = step;
		this.unit = unit;
	}

	/** Position inside the range, from 0 to 1. */
	public double fraction() {
		return (get() - min) / (max - min);
	}

	public void setFraction(double fraction) {
		set(min + fraction * (max - min));
	}

	public void nudge(int steps) {
		set(get() + steps * step);
	}

	public String display() {
		String number = step >= 1 ? Long.toString(Math.round(get())) : String.format(Locale.ROOT, "%.1f", get());
		return number + unit;
	}

	@Override
	protected Double sanitize(Double candidate) {
		if (candidate.isNaN() || candidate.isInfinite()) {
			throw new IllegalArgumentException("not a finite number");
		}

		double snapped = min + Math.round((candidate - min) / step) * step;
		// Rounding to 3 decimals keeps values like 0.30000000000000004 out of the config file.
		return Math.clamp(Math.round(snapped * 1000.0) / 1000.0, min, max);
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	protected Double parse(JsonElement element) {
		return element.getAsDouble();
	}
}
