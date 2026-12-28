package dev.bloodlust.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.Setting;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Saves every module's state, key and settings, and everything about the interface, to one JSON file. */
public final class ConfigStore {
	private static final int FORMAT_VERSION = 1;

	private final JsonFile file;
	private final List<Module> modules;
	/** Settings that don't belong to a module, by the name of their section in the file. */
	private final Map<String, List<Setting<?>>> sections;

	public ConfigStore(Path file, List<Module> modules, Map<String, List<Setting<?>>> sections) {
		this.file = new JsonFile(file);
		this.modules = modules;
		this.sections = sections;
	}

	/** Loads the file. Anything missing or invalid keeps its default. */
	public void load() {
		file.read().ifPresent(this::read);
	}

	/** Goes back to the defaults and takes over what is in here. Keys that are not mentioned stay as they are. */
	void replaceWith(JsonObject root) {
		sections.values().forEach(settings -> settings.forEach(Setting::reset));

		for (Module module : modules) {
			module.setEnabled(false);
			module.settings().forEach(Setting::reset);
		}

		read(root);
	}

	private void read(JsonObject root) {
		sections.forEach((name, settings) -> readSettings(name, settings, root.get(name)));

		if (!(root.get("modules") instanceof JsonObject saved)) {
			Bloodlust.LOGGER.warn("The config has no modules section, using defaults");
			return;
		}

		for (Module module : modules) {
			if (saved.get(module.id()) instanceof JsonObject entry) {
				readModule(module, entry);
			}
		}
	}

	private static void readModule(Module module, JsonObject entry) {
		readField(module.id(), "enabled", entry.get("enabled"), element -> module.setEnabled(element.getAsBoolean()));
		readField(module.id(), "key", entry.get("key"), element -> module.setKey(element.getAsInt()));
		readField(module.id(), "favourite", entry.get("favourite"), element -> module.setFavourite(element.getAsBoolean()));
		readSettings(module.id(), module.settings(), entry.get("settings"));
	}

	private static void readSettings(String owner, List<Setting<?>> settings, JsonElement saved) {
		if (saved instanceof JsonObject values) {
			for (Setting<?> setting : settings) {
				readField(owner, setting.id(), values.get(setting.id()), setting::readJson);
			}
		}
	}

	private static void readField(String owner, String field, JsonElement element, FieldReader reader) {
		if (element == null) {
			return;
		}

		try {
			reader.read(element);
		} catch (JsonParseException | IllegalStateException | IllegalArgumentException | UnsupportedOperationException e) {
			Bloodlust.LOGGER.warn("Ignoring bad config value {}.{}: {}", owner, field, element);
		}
	}

	public void save() {
		file.write(write());
	}

	/** Everything as it is right now. */
	JsonObject write() {
		JsonObject saved = new JsonObject();

		for (Module module : modules) {
			JsonObject entry = new JsonObject();
			entry.addProperty("enabled", module.isEnabled());
			entry.addProperty("key", module.key());
			entry.addProperty("favourite", module.isFavourite());
			entry.add("settings", writeSettings(module.settings()));
			saved.add(module.id(), entry);
		}

		JsonObject root = new JsonObject();
		root.addProperty("version", FORMAT_VERSION);
		sections.forEach((name, settings) -> root.add(name, writeSettings(settings)));
		root.add("modules", saved);
		return root;
	}

	private static JsonObject writeSettings(List<Setting<?>> settings) {
		JsonObject values = new JsonObject();
		settings.forEach(setting -> values.add(setting.id(), setting.toJson()));
		return values;
	}

	@FunctionalInterface
	private interface FieldReader {
		void read(JsonElement element);
	}
}
