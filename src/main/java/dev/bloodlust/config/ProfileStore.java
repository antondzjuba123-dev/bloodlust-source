package dev.bloodlust.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dev.bloodlust.Bloodlust;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * Named copies of the whole configuration, one JSON file each. An account can have a profile that is loaded whenever you
 * start the game with it.
 */
public final class ProfileStore {
	public static final int MAX_NAME_LENGTH = 32;
	private static final int FORMAT_VERSION = 1;
	private static final String EXTENSION = ".json";

	private final Path folder;
	private final JsonFile accountsFile;
	private final ConfigStore config;
	private final Map<String, String> accounts = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
	private List<String> names = List.of();

	public ProfileStore(Path folder, Path accountsFile, ConfigStore config) {
		this.folder = folder;
		this.accountsFile = new JsonFile(accountsFile);
		this.config = config;
	}

	/** Reads which profiles there are, and which accounts they belong to. */
	public void load() {
		accounts.clear();
		accountsFile.read().map(root -> root.get("accounts")).filter(JsonObject.class::isInstance)
				.map(JsonObject.class::cast).ifPresent(saved -> saved.entrySet().forEach(entry -> {
					if (entry.getValue().isJsonPrimitive()) {
						accounts.put(entry.getKey(), entry.getValue().getAsString());
					}
				}));
		refresh();
	}

	/** Looks at the folder again. Files that were copied into it show up after this. */
	public void refresh() {
		if (!Files.isDirectory(folder)) {
			names = List.of();
			return;
		}

		try (Stream<Path> files = Files.list(folder)) {
			names = files.map(file -> file.getFileName().toString()).filter(name -> name.endsWith(EXTENSION))
					.map(name -> name.substring(0, name.length() - EXTENSION.length())).filter(ProfileStore::isValidName)
					.sorted(String.CASE_INSENSITIVE_ORDER).toList();
		} catch (IOException e) {
			Bloodlust.LOGGER.error("Could not look for profiles in {}", folder, e);
		}
	}

	public List<String> names() {
		return names;
	}

	/** The name becomes a file name, so it can't contain anything that means something in a path. */
	public static boolean isValidName(String name) {
		return !name.isBlank() && name.length() <= MAX_NAME_LENGTH && name.equals(name.strip())
				&& name.codePoints().allMatch(c -> Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '_');
	}

	private JsonFile file(String name) {
		if (!isValidName(name)) {
			throw new IllegalArgumentException("Not a name for a profile: " + name);
		}

		return new JsonFile(folder.resolve(name + EXTENSION));
	}

	/** Saves the current configuration under this name, over what was there before. */
	public void save(String name) {
		file(name).write(config.write());
		refresh();
	}

	/** Takes over a profile. Returns false if it is gone or can't be read. */
	public boolean load(String name) {
		Optional<JsonObject> saved = file(name).read();
		saved.ifPresent(root -> {
			config.replaceWith(root);
			config.save();
		});
		return saved.isPresent();
	}

	public void delete(String name) {
		try {
			Files.deleteIfExists(folder.resolve(name + EXTENSION));
		} catch (IOException e) {
			Bloodlust.LOGGER.error("Could not delete the profile {}", name, e);
		}

		if (accounts.values().removeIf(name::equals)) {
			saveAccounts();
		}

		refresh();
	}

	/** The profile as text that can be sent to somebody else. */
	public Optional<String> export(String name) {
		return file(name).read().map(JsonElement::toString);
	}

	/** Saves a profile from text. Returns false if the text is not a profile. */
	public boolean importFrom(String name, String text) {
		try {
			if (JsonParser.parseString(text) instanceof JsonObject root && root.get("modules") instanceof JsonObject) {
				file(name).write(root);
				refresh();
				return true;
			}
		} catch (JsonParseException e) {
			Bloodlust.LOGGER.warn("The text to import is not a profile: {}", e.getMessage());
		}

		return false;
	}

	/** The profile that belongs to this account, if any. */
	public @Nullable String profileOf(String account) {
		return accounts.get(account);
	}

	/** @param profile the profile to load for this account from now on, or null for none */
	public void assign(String account, @Nullable String profile) {
		if (profile == null) {
			accounts.remove(account);
		} else {
			accounts.put(account, profile);
		}

		saveAccounts();
	}

	private void saveAccounts() {
		JsonObject saved = new JsonObject();
		accounts.forEach(saved::addProperty);
		JsonObject root = new JsonObject();
		root.addProperty("version", FORMAT_VERSION);
		root.add("accounts", saved);
		accountsFile.write(root);
	}
}
