package dev.bloodlust.config;

import dev.bloodlust.Bloodlust;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Copies the settings of the client's old name, Duskline, once, so that nobody starts over after the rename. */
public final class LegacyFiles {
	private static final String OLD_NAME = "duskline";
	private static final String NEW_NAME = "bloodlust";

	private LegacyFiles() {
	}

	/** Copies every old file or folder whose new name does not exist yet. The old ones stay where they are. */
	public static boolean copyOldSettings(Path configFolder) {
		boolean copied = false;
		List<Path> old;

		try (Stream<Path> entries = Files.list(configFolder)) {
			old = entries.filter(path -> path.getFileName().toString().startsWith(OLD_NAME)).toList();
		} catch (IOException e) {
			Bloodlust.LOGGER.warn("Could not look for settings of the old name", e);
			return false;
		}

		for (Path path : old) {
			String name = path.getFileName().toString();
			Path target = configFolder.resolve(NEW_NAME + name.substring(OLD_NAME.length()));

			if (Files.exists(target)) {
				continue;
			}

			try {
				copyAll(path, target);
				copied = true;
			} catch (IOException | UncheckedIOException e) {
				Bloodlust.LOGGER.warn("Could not copy {} to {}", path, target, e);
			}
		}

		return copied;
	}

	/** The old purple colours and the old font name become the new ones. Everything else stays as it was. */
	private static String rebrand(String json) {
		return json.replaceAll("(\"palette\"\\s*:\\s*)\"dusk\"", "$1\"bloodlust\"")
				.replaceAll("(\"font\"\\s*:\\s*)\"duskline\"", "$1\"bloodlust\"");
	}

	private static void copyAll(Path from, Path to) throws IOException {
		if (!Files.isDirectory(from)) {
			if (from.getFileName().toString().endsWith(".json")) {
				Files.writeString(to, rebrand(Files.readString(from)));
			} else {
				Files.copy(from, to);
			}

			return;
		}

		Files.createDirectories(to);

		try (Stream<Path> children = Files.list(from)) {
			for (Path child : children.toList()) {
				copyAll(child, to.resolve(child.getFileName().toString()));
			}
		}
	}
}
