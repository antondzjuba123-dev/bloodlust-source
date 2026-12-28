package dev.bloodlust.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Arrays;
import java.util.List;

/** One line of text. An empty one shows the placeholder instead. */
public final class TextSetting extends Setting<String> {
	private final String placeholder;
	private final int maxLength;

	public TextSetting(String id, String name, String defaultValue, String placeholder, int maxLength) {
		super(id, name, defaultValue);
		this.placeholder = placeholder;
		this.maxLength = maxLength;
	}

	public String placeholder() {
		return placeholder;
	}

	public int maxLength() {
		return maxLength;
	}

	public boolean isBlank() {
		return get().isBlank();
	}

	/** The parts between the commas, without the spaces around them. Empty parts are left out. */
	public List<String> parts() {
		return Arrays.stream(get().split(",")).map(String::strip).filter(part -> !part.isEmpty()).toList();
	}

	@Override
	protected String sanitize(String candidate) {
		String oneLine = candidate.replaceAll("\\p{Cntrl}", "");
		return oneLine.substring(0, Math.min(oneLine.length(), maxLength));
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	protected String parse(JsonElement element) {
		return element.getAsString();
	}
}
