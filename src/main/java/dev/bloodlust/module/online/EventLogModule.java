package dev.bloodlust.module.online;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/** A panel with what just happened to you: damage, food, items, attacks, windows and teleports. */
public final class EventLogModule extends Module implements FactSource {
	private static final int TICKS_PER_SECOND = 20;
	/** Nobody moves this far in one tick. */
	private static final double TELEPORT = 10;

	public final NumberSetting rows = add(new NumberSetting("rows", "Rows", 8, 3, 15, 1, ""));
	public final BooleanSetting toLog = add(new BooleanSetting("to_log", "Write to the game log too", false));

	private final Deque<Event> events = new ArrayDeque<>();
	private @Nullable Snapshot before;
	private int now;

	public EventLogModule() {
		super("event_log", "Event Log", "Shows what just happened", Category.ONLINE, Icon.ACTIVITY);
		alsoKnownAs("EventDebugger");
	}

	public void afterAttack(Entity target) {
		if (isActive()) {
			add("Attacked " + target.getName().getString());
		}
	}

	@Override
	protected void onTick(LocalPlayer player) {
		now++;
		Snapshot after = Snapshot.of(player);

		if (before != null) {
			compare(before, after, player);
		}

		before = after;
	}

	private void compare(Snapshot old, Snapshot current, LocalPlayer player) {
		if (current.health != old.health) {
			add(String.format(Locale.ROOT, "Health %.1f to %.1f", old.health, current.health));
		}

		if (current.food != old.food) {
			add("Food " + old.food + " to " + current.food);
		}

		if (!current.item.equals(old.item)) {
			add("Holding " + current.item);
		}

		if (!current.window.equals(old.window)) {
			add(current.window.isEmpty() ? "Closed " + old.window : "Opened " + current.window);
		}

		if (current.effects != old.effects) {
			add("Effects " + old.effects + " to " + current.effects);
		}

		if (!current.world.equals(old.world)) {
			add("Went to " + current.world);
		} else if (player.position().distanceTo(player.oldPosition()) > TELEPORT) {
			add("Teleported to " + player.blockPosition().toShortString());
		}
	}

	private void add(String text) {
		events.addFirst(new Event(now, text));

		while (events.size() > rows.get()) {
			events.removeLast();
		}

		if (toLog.get()) {
			Bloodlust.LOGGER.info("[Event] {}", text);
		}
	}

	@Override
	public List<Fact> facts() {
		return events.isEmpty() ? List.of(new Fact("Nothing yet", "")) : events.stream()
				.map(event -> new Fact((now - event.tick) / TICKS_PER_SECOND + " s", event.text)).toList();
	}

	@Override
	protected void onDeactivate() {
		events.clear();
		before = null;
	}

	private record Event(int tick, String text) {
	}

	private record Snapshot(float health, int food, String item, String window, int effects, String world) {
		static Snapshot of(LocalPlayer player) {
			Minecraft minecraft = Minecraft.getInstance();
			String window = minecraft.screen == null ? "" : minecraft.screen.getTitle().getString();
			return new Snapshot(player.getHealth(), player.getFoodData().getFoodLevel(),
					player.getMainHandItem().getHoverName().getString(),
					minecraft.screen != null && window.isBlank() ? "a window" : window, player.getActiveEffects().size(),
					player.level().dimension().identifier().getPath());
		}
	}
}
