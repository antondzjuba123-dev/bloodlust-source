package dev.bloodlust.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Any number of choices out of an enum. */
public final class MultiSetting<E extends Enum<E> & Labeled> extends Setting<Set<E>> implements OptionSetting<E> {
	private final Class<E> type;

	public MultiSetting(String id, String name, Class<E> type, Set<E> defaultValue) {
		super(id, name, Collections.unmodifiableSet(copy(type, defaultValue)));
		this.type = type;
	}

	private static <E extends Enum<E>> EnumSet<E> copy(Class<E> type, Set<E> source) {
		EnumSet<E> result = EnumSet.noneOf(type);
		result.addAll(source);
		return result;
	}

	@Override
	protected Set<E> sanitize(Set<E> candidate) {
		return Collections.unmodifiableSet(copy(type, candidate));
	}

	@Override
	public List<E> options() {
		return List.of(type.getEnumConstants());
	}

	@Override
	public boolean isSelected(E option) {
		return get().contains(option);
	}

	@Override
	public void choose(E option) {
		EnumSet<E> next = copy(type, get());

		if (!next.remove(option)) {
			next.add(option);
		}

		set(next);
	}

	@Override
	public JsonElement toJson() {
		JsonArray array = new JsonArray();
		get().forEach(option -> array.add(option.name().toLowerCase(Locale.ROOT)));
		return array;
	}

	@Override
	protected Set<E> parse(JsonElement element) {
		EnumSet<E> result = EnumSet.noneOf(type);

		for (JsonElement entry : element.getAsJsonArray()) {
			result.add(Enum.valueOf(type, entry.getAsString().toUpperCase(Locale.ROOT)));
		}

		return result;
	}
}
