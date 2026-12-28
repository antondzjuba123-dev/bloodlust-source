package dev.bloodlust.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** An on/off option. */
public final class BooleanSetting extends Setting<Boolean> {
	public BooleanSetting(String id, String name, boolean defaultValue) {
		super(id, name, defaultValue);
	}

	public void toggle() {
		set(!get());
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	protected Boolean parse(JsonElement element) {
		if (!element.getAsJsonPrimitive().isBoolean()) {
			throw new IllegalArgumentException("not a boolean");
		}

		return element.getAsBoolean();
	}
}
