package dev.bloodlust.module.online;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.PeopleStore.Person;
import dev.bloodlust.config.Relation;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.TextSetting;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraft.client.player.LocalPlayer;

/**
 * Answers teleport requests and party invitations from the friends on your People page, and from nobody else. The name
 * in the command comes from your own list, so a faked message can't let in a stranger.
 */
public final class AutoAcceptModule extends Module {
	private static final int BREAK_SECONDS = 3;
	private static final double DELAY = 0.5;
	private static final String NAME = "{name}";
	private static final List<String> TELEPORT = List.of("teleport", "tpa");
	private static final List<String> PARTY = List.of("party", "invite");

	public final TextSetting teleport = add(new TextSetting("teleport", "Accept a teleport with", "/tpaccept {name}",
			"Don't accept", ChatLine.MAX_LENGTH));
	public final TextSetting party = add(new TextSetting("party", "Accept a party with", "/party accept {name}",
			"Don't accept", ChatLine.MAX_LENGTH));

	private final DelayedLine line = new DelayedLine(BREAK_SECONDS);

	public AutoAcceptModule() {
		super("auto_accept", "Auto Accept", "Accepts requests of friends", Category.ONLINE, Icon.ACCEPT);
	}

	public void onGameText(String text) {
		if (!isActive()) {
			return;
		}

		String message = text.toLowerCase(Locale.ROOT);
		String command = PARTY.stream().allMatch(message::contains) ? party.get()
				: TELEPORT.stream().anyMatch(message::contains) ? teleport.get() : "";

		Bloodlust.people().all().stream().filter(person -> person.relation() == Relation.FRIEND).map(Person::name)
				.filter(name -> mentions(text, name)).findFirst()
				.ifPresent(name -> line.send(command.replace(NAME, name), DELAY));
	}

	/** The whole name, not a part of a longer one. */
	private static boolean mentions(String text, String name) {
		return Pattern.compile("(?<!\\w)" + Pattern.quote(name) + "(?!\\w)", Pattern.CASE_INSENSITIVE).matcher(text).find();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		line.tick(player);
	}

	@Override
	protected void onDeactivate() {
		line.cancel();
	}
}
