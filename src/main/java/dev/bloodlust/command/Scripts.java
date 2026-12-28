package dev.bloodlust.command;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.ProfileStore;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

/** Text files with a command on every line, in a folder next to the config. One can run at a time, a line per tick. */
final class Scripts {
	private static final String EXTENSION = ".txt";
	private static final String COMMENT = "#";
	private static final int TICKS_PER_SECOND = 20;
	private static final String EXAMPLE = """
			# Every line is a Bloodlust command, without the dot that you type in the chat.
			# Start this one by typing: .run example
			toggle fullbright on
			wait 2
			toggle fullbright off

			# A line that starts with a slash goes to the server:
			# /home
			# And this sends a chat message:
			# say Hello
			""";

	private final Path folder;
	private final Deque<String> lines = new ArrayDeque<>();
	private int pause;

	Scripts(Path folder) {
		this.folder = folder;
	}

	List<String> names() {
		if (!Files.isDirectory(folder)) {
			return List.of();
		}

		try (Stream<Path> files = Files.list(folder)) {
			return files.map(file -> file.getFileName().toString()).filter(name -> name.endsWith(EXTENSION))
					.map(name -> name.substring(0, name.length() - EXTENSION.length())).filter(ProfileStore::isValidName)
					.sorted(String.CASE_INSENSITIVE_ORDER).toList();
		} catch (IOException e) {
			Bloodlust.LOGGER.error("Could not look for scripts in {}", folder, e);
			return List.of();
		}
	}

	/** Shows the folder outside the game. The first time, there is an example in it. */
	void openFolder() {
		try {
			if (!Files.isDirectory(folder)) {
				Files.createDirectories(folder);
				Files.writeString(folder.resolve("example" + EXTENSION), EXAMPLE);
			}
		} catch (IOException e) {
			Bloodlust.LOGGER.error("Could not make the folder {}", folder, e);
			throw new CommandException("Could not make the folder for scripts");
		}

		Util.getPlatform().openPath(folder);
	}

	/** Starts a script from the top. One that is still running ends here. */
	void start(String name) {
		String known = names().stream().filter(name::equalsIgnoreCase).findFirst()
				.orElseThrow(() -> new CommandException("There is no script called " + name));

		try {
			List<String> read = Files.readAllLines(folder.resolve(known + EXTENSION));
			stop();
			read.stream().map(String::strip).filter(line -> !line.isEmpty() && !line.startsWith(COMMENT)).forEach(lines::add);
		} catch (IOException e) {
			Bloodlust.LOGGER.error("Could not read the script {}", known, e);
			throw new CommandException("Could not read that script");
		}
	}

	/** Returns whether there was something to stop. */
	boolean stop() {
		boolean running = !lines.isEmpty();
		lines.clear();
		pause = 0;
		return running;
	}

	void waitFor(double seconds) {
		pause = Math.max(pause, (int) Math.round(seconds * TICKS_PER_SECOND));
	}

	void tick(@Nullable LocalPlayer player, Commands commands) {
		if (player == null) {
			stop();
		} else if (pause > 0) {
			pause--;
		} else if (!lines.isEmpty() && !commands.runLine(lines.removeFirst())) {
			stop();
		}
	}
}
