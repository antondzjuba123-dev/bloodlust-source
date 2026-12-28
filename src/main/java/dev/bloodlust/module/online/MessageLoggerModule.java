package dev.bloodlust.module.online;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

/** Saves everything said in the chat, with the server and the time, to a file in the logs folder. It only looks. */
public final class MessageLoggerModule extends Module {
	private static final Path FOLDER = FabricLoader.getInstance().getGameDir().resolve("logs");
	private static final String SINGLE_FILE = "bloodlust-chat.txt";
	private static final String SERVER_FOLDER = "bloodlust-chat";
	private static final String OWN_WORLD = "singleplayer";
	private static final int MAX_NAME_LENGTH = 64;
	private static final long MAX_BYTES = 50_000_000;
	private static final int TICKS_BETWEEN_WRITES = 20;
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);

	public final BooleanSetting system = add(new BooleanSetting("system", "Messages of the server", true));
	public final BooleanSetting perServer = add(new BooleanSetting("per_server", "One file for each server", true));

	private record Pending(Path file, String line) {
	}

	/** Lines wait here until the next write, so that the game never waits for the disk. */
	private final Queue<Pending> waiting = new ConcurrentLinkedQueue<>();
	/** One write after the other, on a thread for files. */
	private CompletableFuture<?> writing = CompletableFuture.completedFuture(null);
	/** Why writing stopped, set by that thread. */
	private volatile @Nullable String problem;
	private int ticks;

	public MessageLoggerModule() {
		super("message_logger", "Message Logger", "Saves the chat to a file", Category.ONLINE, Icon.SAVE);
		ChatPipeline.add(ChatPipeline.WATCH, this::log);
	}

	private Component log(Component line, ChatComponent chat, boolean isSystem) {
		// Looking changes nothing, so this keeps going while you are dead too.
		if (isEnabled() && Minecraft.getInstance().level != null && (system.get() || !isSystem) && problem == null) {
			String server = serverName();
			String text = line.getString().replace("\r", " ").replace("\n", " ");
			waiting.add(new Pending(fileFor(server), "[" + LocalDateTime.now().format(TIME) + "] [" + server + "] " + text));
		}

		return line;
	}

	private static String serverName() {
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		ServerData data = connection == null ? null : connection.getServerData();
		return data == null || data.ip.isBlank() ? OWN_WORLD : data.ip;
	}

	private Path fileFor(String server) {
		if (!perServer.get()) {
			return FOLDER.resolve(SINGLE_FILE);
		}

		String safe = server.replaceAll("[^A-Za-z0-9._-]", "_");
		return FOLDER.resolve(SERVER_FOLDER).resolve(safe.substring(0, Math.min(safe.length(), MAX_NAME_LENGTH)) + ".txt");
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		problem = null;
		Bloodlust.toasts().tell(icon(), "Message Logger", "Writing to logs/" + (perServer.get() ? SERVER_FOLDER : SINGLE_FILE));
	}

	@Override
	protected void onTick(LocalPlayer player) {
		String trouble = problem;

		if (trouble != null) {
			waiting.clear();
			setEnabled(false);
			Bloodlust.toasts().warn("Message Logger stopped", trouble);
		} else if (++ticks % TICKS_BETWEEN_WRITES == 0) {
			flush();
		}
	}

	/** Also runs while you are dead or in the menu, so that nothing waits long. */
	@Override
	protected void onIdleTick(LocalPlayer player) {
		if (!waiting.isEmpty() && ++ticks % TICKS_BETWEEN_WRITES == 0) {
			flush();
		}
	}

	/** Hands everything that is waiting to the thread that writes. */
	private void flush() {
		Map<Path, List<String>> byFile = new LinkedHashMap<>();

		for (Pending next = waiting.poll(); next != null; next = waiting.poll()) {
			byFile.computeIfAbsent(next.file(), file -> new ArrayList<>()).add(next.line());
		}

		if (!byFile.isEmpty()) {
			writing = writing.thenRunAsync(() -> byFile.forEach(this::write), Util.ioPool());
		}
	}

	/** Runs on the thread for files. */
	private void write(Path file, List<String> lines) {
		try {
			Files.createDirectories(file.getParent());
			Files.write(file, lines, StandardOpenOption.CREATE, StandardOpenOption.APPEND);

			if (Files.size(file) > MAX_BYTES) {
				problem = "A file has reached 50 MB";
			}
		} catch (IOException | RuntimeException e) {
			Bloodlust.LOGGER.warn("Could not write to {}", file, e);
			problem = "The file could not be written";
		}
	}

	/** What is still waiting goes into the file as well. */
	@Override
	protected void onDeactivate() {
		flush();
		ticks = 0;
	}

	@Override
	protected void onWorldLeft() {
		flush();
	}
}
