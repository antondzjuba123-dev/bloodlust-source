package dev.bloodlust.module.online;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.TextSetting;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

/** Writes what your game and the server send each other to logs/bloodlust-packets.txt. It only looks, it changes nothing. */
public final class PacketLoggerModule extends Module {
	private static final Path FILE = FabricLoader.getInstance().getGameDir().resolve("logs/bloodlust-packets.txt");
	private static final long MAX_BYTES = 50_000_000;
	private static final int MAX_FILTER_LENGTH = 120;
	private static final int TICKS_BETWEEN_WRITES = 20;

	public final BooleanSetting sent = add(new BooleanSetting("sent", "What you send", true));
	public final BooleanSetting received = add(new BooleanSetting("received", "What you receive", true));
	public final BooleanSetting values = add(new BooleanSetting("values", "Write the contents too", false));
	public final TextSetting only = add(new TextSetting("only", "Only names with", "", "All, or for example: move, sound",
			MAX_FILTER_LENGTH));

	/** Packets arrive on the network thread, the file is written from the game's. */
	private final Queue<String> waiting = new ConcurrentLinkedQueue<>();
	private volatile List<String> filter = List.of();
	/** One write after the other, on a thread for files, so the game never waits for the disk. */
	private CompletableFuture<?> writing = CompletableFuture.completedFuture(null);
	/** Why writing stopped, set by that thread. */
	private volatile @Nullable String problem;
	private int ticks;

	public PacketLoggerModule() {
		super("packet_logger", "Packet Logger", "Writes packets to a file", Category.ONLINE, Icon.FOLDER);
	}

	/** Called from the network thread. */
	public void onPacket(Packet<?> packet, boolean outgoing) {
		if (!isActive() || !(outgoing ? sent : received).get()) {
			return;
		}

		String name = PacketText.nameOf(packet);
		List<String> wanted = filter;

		if (wanted.isEmpty() || wanted.stream().anyMatch(name::contains)) {
			waiting.add(LocalTime.now().truncatedTo(ChronoUnit.MILLIS) + (outgoing ? " > " : " < ") + name
					+ (values.get() ? PacketText.valuesOf(packet) : ""));
		}
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		problem = null;
		Bloodlust.toasts().tell(icon(), "Packet Logger", "Writing to logs/bloodlust-packets.txt");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		filter = only.parts();
		String trouble = problem;

		if (trouble != null) {
			waiting.clear();
			setEnabled(false);
			Bloodlust.toasts().warn("Packet Logger stopped", trouble);
		} else if (++ticks % TICKS_BETWEEN_WRITES == 0) {
			flush();
		}
	}

	/** Hands everything that is waiting to the thread that writes. */
	private void flush() {
		List<String> lines = new ArrayList<>();

		for (String line = waiting.poll(); line != null; line = waiting.poll()) {
			lines.add(line);
		}

		if (!lines.isEmpty()) {
			writing = writing.thenRunAsync(() -> write(lines), Util.ioPool());
		}
	}

	/** Runs on the thread for files. */
	private void write(List<String> lines) {
		try {
			Files.createDirectories(FILE.getParent());
			Files.write(FILE, lines, StandardOpenOption.CREATE, StandardOpenOption.APPEND);

			if (Files.size(FILE) > MAX_BYTES) {
				problem = "The file has reached 50 MB";
			}
		} catch (IOException | RuntimeException e) {
			Bloodlust.LOGGER.warn("Could not write to {}", FILE, e);
			problem = "The file could not be written";
		}
	}

	/** What is still waiting goes into the file as well. */
	@Override
	protected void onDeactivate() {
		flush();
		ticks = 0;
	}
}