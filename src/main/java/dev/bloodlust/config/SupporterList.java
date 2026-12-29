package dev.bloodlust.config;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.visuals.Headpiece;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/** The people who support Bloodlust on Patreon, by their Minecraft names. */
public final class SupporterList {
	/** The newest list, so that new supporters get their cape without a new version of the mod. */
	private static final String ADDRESS = "https://bloodlustclient.com/capes.txt";
	/** Counts until the newest list has arrived, and when the website can't be reached. */
	private static final String BUNDLED = "/assets/bloodlust/supporters.txt";
	private static final Duration PATIENCE = Duration.ofSeconds(10);
	private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
	private static final String CAPE = "[cape]";
	private static final String GOLD = "[gold]";

	/** Replaced as a whole and never changed, because the newest list arrives on another thread. */
	private volatile Map<String, Supporter> supporters = Map.of();

	public void load() {
		try (InputStream file = SupporterList.class.getResourceAsStream(BUNDLED)) {
			if (file != null) {
				read(new String(file.readAllBytes(), StandardCharsets.UTF_8));
			}
		} catch (IOException e) {
			Bloodlust.LOGGER.warn("Could not read the list of supporters", e);
		}

		download(ADDRESS);
	}

	/** Fetches the newest list in the background. If that fails, the list that is already there stays. */
	public void download(String address) {
		HttpClient client = HttpClient.newBuilder().connectTimeout(PATIENCE).build();
		HttpRequest request = HttpRequest.newBuilder(URI.create(address)).timeout(PATIENCE).build();
		client.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).whenComplete((answer, problem) -> {
			if (problem != null || answer.statusCode() != 200 || !read(answer.body())) {
				Bloodlust.LOGGER.info("The newest list of supporters is not available, so the one in the mod is used");
			}
		});
	}

	/** Returns false, and changes nothing, if this is not a list of supporters. */
	public boolean read(String text) {
		Map<String, Supporter> found = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		String heading = "";

		for (String line : text.lines().map(String::strip).toList()) {
			if (line.isEmpty() || line.startsWith("#")) {
				continue;
			}

			if (line.equalsIgnoreCase(CAPE) || line.equalsIgnoreCase(GOLD)) {
				heading = line.toLowerCase(Locale.ROOT);
				continue;
			}

			boolean gold = heading.equals(GOLD);
			String[] words = line.split("\\s+", 2);
			Headpiece headpiece = !gold ? Headpiece.NOTHING : words.length == 1 ? Headpiece.CROWN : Headpiece.named(words[1]);

			// Only complete names. Otherwise "John Smith" would give the cape of John Smith to somebody called John.
			if (heading.isEmpty() || !NAME.matcher(words[0]).matches() || headpiece == null || !gold && words.length > 1) {
				Bloodlust.LOGGER.warn("Ignoring a line in the list of supporters: {}", line);
				continue;
			}

			// Somebody who is on both lists keeps the better one.
			found.merge(words[0], new Supporter(gold, headpiece), (old, other) -> old.gold() ? old : other);
		}

		if (heading.isEmpty()) {
			return false;
		}

		supporters = Collections.unmodifiableMap(found);
		return true;
	}

	/** Null for everybody who is not on the list. */
	public @Nullable Supporter find(String name) {
		return supporters.get(name);
	}

	/** What somebody gets, and what they wear on the screens of others. */
	public record Supporter(boolean gold, Headpiece headpiece) {
	}
}
