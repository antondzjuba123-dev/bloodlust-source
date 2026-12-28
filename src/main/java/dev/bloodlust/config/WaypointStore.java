package dev.bloodlust.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.waypoint.Waypoint;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.LevelResource;

/** Every waypoint, kept apart per world and server, in a JSON file of its own. Changes are saved right away. */
public final class WaypointStore {
	private static final int FORMAT_VERSION = 1;

	private final JsonFile file;
	private final Map<String, List<Waypoint>> worlds = new TreeMap<>();

	public WaypointStore(Path file) {
		this.file = new JsonFile(file);
	}

	public void load() {
		worlds.clear();
		file.read().map(root -> root.get("worlds")).filter(JsonObject.class::isInstance).map(JsonObject.class::cast)
				.ifPresent(saved -> saved.entrySet().forEach(entry -> readWorld(entry.getKey(), entry.getValue())));
	}

	private void readWorld(String world, JsonElement element) {
		if (!(element instanceof JsonArray entries)) {
			return;
		}

		List<Waypoint> waypoints = new ArrayList<>();

		for (JsonElement entry : entries) {
			try {
				waypoints.add(read(entry.getAsJsonObject()));
			} catch (RuntimeException e) {
				Bloodlust.LOGGER.warn("Ignoring a bad waypoint in {}: {}", world, entry);
			}
		}

		worlds.put(world, waypoints);
	}

	private static Waypoint read(JsonObject entry) {
		BlockPos pos = new BlockPos(entry.get("x").getAsInt(), entry.get("y").getAsInt(), entry.get("z").getAsInt());
		return new Waypoint(entry.get("name").getAsString(), pos, entry.get("dimension").getAsString(),
				entry.get("visible").getAsBoolean(), entry.get("death").getAsBoolean());
	}

	private void save() {
		JsonObject saved = new JsonObject();

		worlds.forEach((world, waypoints) -> {
			if (!waypoints.isEmpty()) {
				JsonArray entries = new JsonArray();
				waypoints.forEach(waypoint -> entries.add(write(waypoint)));
				saved.add(world, entries);
			}
		});

		JsonObject root = new JsonObject();
		root.addProperty("version", FORMAT_VERSION);
		root.add("worlds", saved);
		file.write(root);
	}

	private static JsonObject write(Waypoint waypoint) {
		JsonObject entry = new JsonObject();
		entry.addProperty("name", waypoint.name());
		entry.addProperty("x", waypoint.pos().getX());
		entry.addProperty("y", waypoint.pos().getY());
		entry.addProperty("z", waypoint.pos().getZ());
		entry.addProperty("dimension", waypoint.dimension());
		entry.addProperty("visible", waypoint.visible());
		entry.addProperty("death", waypoint.death());
		return entry;
	}

	/** The waypoints of the world the player is in, newest first. */
	public List<Waypoint> here() {
		return List.copyOf(worlds.getOrDefault(currentWorld(), List.of()));
	}

	/** Adds a waypoint to this world. There is only ever one for the latest death. */
	public void add(Waypoint waypoint) {
		List<Waypoint> waypoints = worlds.computeIfAbsent(currentWorld(), world -> new ArrayList<>());

		if (waypoint.death()) {
			waypoints.removeIf(Waypoint::death);
		}

		waypoints.addFirst(waypoint);
		save();
	}

	public void remove(Waypoint waypoint) {
		worlds.getOrDefault(currentWorld(), new ArrayList<>()).remove(waypoint);
		save();
	}

	public void setVisible(Waypoint waypoint, boolean visible) {
		worlds.getOrDefault(currentWorld(), new ArrayList<>())
				.replaceAll(it -> it.equals(waypoint) ? it.withVisible(visible) : it);
		save();
	}

	/** The save folder in singleplayer, otherwise the address of the server. */
	private static String currentWorld() {
		Minecraft minecraft = Minecraft.getInstance();
		IntegratedServer local = minecraft.getSingleplayerServer();

		if (local != null) {
			return "world/" + local.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
		}

		ServerData server = minecraft.getCurrentServer();

		if (server == null) {
			return "server/unknown";
		}

		return server.isRealm() ? "realm/" + server.name : "server/" + server.ip;
	}
}
