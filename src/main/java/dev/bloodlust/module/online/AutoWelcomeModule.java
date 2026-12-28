package dev.bloodlust.module.online;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.Relation;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.TextSetting;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.player.LocalPlayer;

/**
 * Greets players who join with a message you wrote. Each player is greeted once in a while, no more than a few greetings
 * go out per minute, and nobody is greeted when many join at once.
 */
public final class AutoWelcomeModule extends Module {
	private static final int TICKS_PER_MINUTE = 60 * DelayedLine.TICKS_PER_SECOND;
	private static final int MAX_AT_ONCE = 3;
	private static final int MAX_WAITING = 3;
	private static final double GAP = 4;
	private static final String NAME = "{name}";
	private static final Pattern PLAYER_NAME = Pattern.compile("\\w{1,16}");

	public final TextSetting message = add(new TextSetting("message", "Message", "Welcome, {name}!", "Nothing",
			ChatLine.MAX_LENGTH));
	public final NumberSetting delay = add(new NumberSetting("delay", "Wait", 3, 1, 30, 1, " seconds"));
	public final BooleanSetting friendsOnly = add(new BooleanSetting("friends_only", "Only friends", false));
	public final NumberSetting cooldown = add(new NumberSetting("cooldown", "The same player again after", 30, 1, 180, 1,
			" min"));
	public final NumberSetting perMinute = add(new NumberSetting("per_minute", "At most", 3, 1, 10, 1, " per minute"));

	private final PlayerWatch watch = new PlayerWatch();
	private final LineQueue queue = new LineQueue(MAX_WAITING, GAP);
	private final Map<String, Integer> greeted = new HashMap<>();
	private final Deque<Integer> recentGreetings = new ArrayDeque<>();
	private int ticks;

	public AutoWelcomeModule() {
		super("auto_welcome", "Auto Welcome", "Greets players who join", Category.ONLINE, Icon.PEOPLE);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		ticks++;
		PlayerWatch.Change change = watch.poll();

		// A crowd that arrives together is a restart or a lag spike, not somebody to say hello to.
		if (change.joined().size() <= MAX_AT_ONCE) {
			change.joined().forEach(this::greet);
		}

		queue.tick(player);
	}

	private void greet(String name) {
		String key = name.toLowerCase(Locale.ROOT);
		Integer last = greeted.get(key);

		while (!recentGreetings.isEmpty() && ticks - recentGreetings.peekFirst() > TICKS_PER_MINUTE) {
			recentGreetings.removeFirst();
		}

		boolean allowed = PLAYER_NAME.matcher(name).matches() && !message.isBlank()
				&& (!friendsOnly.get() || Bloodlust.people().relationOf(name) == Relation.FRIEND)
				&& (last == null || ticks - last >= cooldown.get() * TICKS_PER_MINUTE)
				&& recentGreetings.size() < perMinute.get();

		if (allowed && queue.offer(message.get().replace(NAME, name), delay.get())) {
			greeted.put(key, ticks);
			recentGreetings.addLast(ticks);
		}
	}

	@Override
	protected void onDeactivate() {
		watch.reset();
		queue.clear();
	}

	@Override
	protected void onWorldLeft() {
		onDeactivate();
		greeted.clear();
		recentGreetings.clear();
		ticks = 0;
	}
}
