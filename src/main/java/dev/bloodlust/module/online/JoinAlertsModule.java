package dev.bloodlust.module.online;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.Relation;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;

/** Tells you in the chat when a player joins or leaves the server, which it sees in the tab list. */
public final class JoinAlertsModule extends Module {
	/** More changes than this at once are a server restart or a lag spike, and become one line. */
	private static final int MAX_LINES = 4;
	private static final float LEAVE_PITCH = 0.7F;

	public final BooleanSetting joins = add(new BooleanSetting("joins", "Joins", true));
	public final BooleanSetting leaves = add(new BooleanSetting("leaves", "Leaves", true));
	public final BooleanSetting friendsOnly = add(new BooleanSetting("friends_only", "Only friends", false));
	public final BooleanSetting sound = add(new BooleanSetting("sound", "Play a sound", true));

	private final PlayerWatch watch = new PlayerWatch();

	public JoinAlertsModule() {
		super("join_alerts", "Join Alerts", "Tells you who joins or leaves", Category.ONLINE, Icon.ADD_PERSON);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		PlayerWatch.Change change = watch.poll();

		if (!change.isEmpty()) {
			announce(joins.get() ? wanted(change.joined()) : List.of(), "joined", Theme.GOOD, 1);
			announce(leaves.get() ? wanted(change.left()) : List.of(), "left", Theme.DANGER, LEAVE_PITCH);
		}
	}

	private List<String> wanted(List<String> names) {
		return friendsOnly.get() ? names.stream().filter(name -> Bloodlust.people().relationOf(name) == Relation.FRIEND).toList()
				: names;
	}

	private void announce(List<String> names, String what, int color, float pitch) {
		if (names.isEmpty()) {
			return;
		}

		if (names.size() > MAX_LINES) {
			ChatNotice.say(names.size() + " players " + what + " the server", color);
		} else {
			names.forEach(name -> ChatNotice.say(name + " " + what + " the server", color));
		}

		if (sound.get()) {
			AlertSound.PING.play(pitch);
		}
	}

	@Override
	protected void onDeactivate() {
		watch.reset();
	}

	@Override
	protected void onWorldLeft() {
		watch.reset();
	}
}
