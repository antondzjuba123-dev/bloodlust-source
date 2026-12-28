package dev.bloodlust.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/** One configurable value of a module. Knows its default and how to turn itself into JSON and back. */
public abstract class Setting<T> {
	private final String id;
	private final String name;
	private final T defaultValue;
	private T value;
	private BooleanSupplier shown = () -> true;

	protected Setting(String id, String name, T defaultValue) {
		this.id = id;
		this.name = name;
		this.defaultValue = defaultValue;
		this.value = defaultValue;
	}

	/** Stable key used in the config file. */
	public final String id() {
		return id;
	}

	/** Label shown in the interface. */
	public final String name() {
		return name;
	}

	/** Leaves the setting out of the interface while this is false, for example because another one makes it pointless. */
	public final void showWhen(BooleanSupplier condition) {
		shown = condition;
	}

	public final boolean isShown() {
		return shown.getAsBoolean();
	}

	public final T get() {
		return value;
	}

	public final void set(T newValue) {
		value = sanitize(Objects.requireNonNull(newValue, id));
	}

	public final void reset() {
		value = defaultValue;
	}

	/** Forces a value into the allowed range. Runs on every change, including values read from disk. */
	protected T sanitize(T candidate) {
		return candidate;
	}

	public abstract JsonElement toJson();

	/** @throws JsonParseException if the element does not hold a usable value */
	public final void readJson(JsonElement element) {
		try {
			set(parse(element));
		} catch (IllegalStateException | IllegalArgumentException | UnsupportedOperationException e) {
			throw new JsonParseException("Bad value for setting '" + id + "': " + element, e);
		}
	}

	protected abstract T parse(JsonElement element);
}
