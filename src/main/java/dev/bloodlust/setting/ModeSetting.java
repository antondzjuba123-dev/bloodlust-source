package dev.bloodlust.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.Locale;

/** Exactly one choice out of an enum. */
public final class ModeSetting<E extends Enum<E> & Labeled> extends Setting<E> implements OptionSetting<E> {
	private final Class<E> type;

	public ModeSetting(String id, String name, E defaultValue) {
		super(id, name, defaultValue);
		this.type = defaultValue.getDeclaringClass();
	}

	@Override
	public List<E> options() {
		return List.of(type.getEnumConstants());
	}

	@Override
	public boolean isSelected(E option) {
		return get() == option;
	}

	@Override
	public void choose(E option) {
		set(option);
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get().name().toLowerCase(Locale.ROOT));
	}

	@Override
	protected E parse(JsonElement element) {
		return Enum.valueOf(type, element.getAsString().toUpperCase(Locale.ROOT));
	}
}
