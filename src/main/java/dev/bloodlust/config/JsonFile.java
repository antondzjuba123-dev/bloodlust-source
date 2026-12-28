package dev.bloodlust.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dev.bloodlust.Bloodlust;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

/** Reads and writes one JSON file without ever losing what was in it. */
final class JsonFile {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final Path file;

	JsonFile(Path file) {
		this.file = file;
	}

	/** Empty if there is no file yet or it can't be used. An unreadable file is set aside, not lost. */
	Optional<JsonObject> read() {
		if (!Files.exists(file)) {
			return Optional.empty();
		}

		try {
			return Optional.of(JsonParser.parseString(Files.readString(file)).getAsJsonObject());
		} catch (IOException e) {
			Bloodlust.LOGGER.error("Could not read {}, using defaults", file, e);
		} catch (JsonParseException | IllegalStateException e) {
			Bloodlust.LOGGER.error("{} is not valid JSON, using defaults", file, e);
			setAside();
		}

		return Optional.empty();
	}

	private void setAside() {
		Path backup = file.resolveSibling(file.getFileName() + ".broken");

		try {
			Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
			Bloodlust.LOGGER.warn("Moved the broken file to {}", backup);
		} catch (IOException e) {
			Bloodlust.LOGGER.error("Could not set the broken file aside", e);
		}
	}

	void write(JsonObject root) {
		// Write to a second file first, so a crash halfway through can never leave a half-written one.
		Path temporary = file.resolveSibling(file.getFileName() + ".tmp");

		try {
			Files.createDirectories(file.getParent());
			Files.writeString(temporary, GSON.toJson(root));
			moveIntoPlace(temporary);
		} catch (IOException e) {
			Bloodlust.LOGGER.error("Could not save {}", file, e);
		}
	}

	private void moveIntoPlace(Path temporary) throws IOException {
		try {
			Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
		}
	}
}
