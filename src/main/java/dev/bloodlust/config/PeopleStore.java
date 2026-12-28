package dev.bloodlust.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.bloodlust.Bloodlust;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** Your friends and targets by name, in a JSON file of their own. Changes are saved right away. */
public final class PeopleStore {
	private static final int FORMAT_VERSION = 1;

	private final JsonFile file;
	private final Map<String, Relation> people = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

	public PeopleStore(Path file) {
		this.file = new JsonFile(file);
	}

	public void load() {
		people.clear();
		file.read().map(root -> root.get("people")).filter(JsonObject.class::isInstance).map(JsonObject.class::cast)
				.ifPresent(saved -> saved.entrySet().forEach(entry -> read(entry.getKey(), entry.getValue())));
	}

	private void read(String name, JsonElement relation) {
		try {
			people.put(name, Relation.valueOf(relation.getAsString().toUpperCase(Locale.ROOT)));
		} catch (RuntimeException e) {
			Bloodlust.LOGGER.warn("Ignoring a bad entry in the list of people: {} {}", name, relation);
		}
	}

	private void save() {
		JsonObject saved = new JsonObject();
		people.forEach((name, relation) -> saved.addProperty(name, relation.name().toLowerCase(Locale.ROOT)));
		JsonObject root = new JsonObject();
		root.addProperty("version", FORMAT_VERSION);
		root.add("people", saved);
		file.write(root);
	}

	/** Everyone on the list, in alphabetical order. */
	public List<Person> all() {
		return people.entrySet().stream().map(entry -> new Person(entry.getKey(), entry.getValue())).toList();
	}

	public void set(String name, Relation relation) {
		people.remove(name); // Otherwise the old capitals would stay.
		people.put(name, relation);
		save();
	}

	/** Returns false if nobody with this name is on the list. */
	public boolean remove(String name) {
		boolean known = people.remove(name) != null;

		if (known) {
			save();
		}

		return known;
	}

	public @Nullable Relation relationOf(String name) {
		return people.get(name);
	}

	public @Nullable Relation relationOf(Entity entity) {
		return entity instanceof Player player ? relationOf(player.getGameProfile().name()) : null;
	}

	public boolean isFriend(Entity entity) {
		return relationOf(entity) == Relation.FRIEND;
	}

	public boolean isTarget(Entity entity) {
		return relationOf(entity) == Relation.TARGET;
	}

	public record Person(String name, Relation relation) {
	}
}
