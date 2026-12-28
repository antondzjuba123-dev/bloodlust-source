package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.TextSetting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.player.LocalPlayer;

/**
 * Short commands of your own that stand for longer ones, or for several in a row. Typing "/gm" can send
 * "/gamemode creative". Expanded lines are never looked at again, so an alias can't start itself, and they go out one
 * second apart.
 */
public final class CommandAliasesModule extends Module {
	private static final int MAX_TABLE = 800;
	private static final int MAX_COMMANDS = 5;
	private static final double DELAY = 0.2;
	private static final double GAP = 1;
	private static final String ALIAS_SEPARATOR = "|";
	private static final String COMMAND_SEPARATOR = ";";
	private static final String ARGUMENTS = "{args}";
	private static final Pattern ALIAS_NAME = Pattern.compile("[a-z0-9_]{1,24}");

	public final TextSetting aliases = add(new TextSetting("aliases", "Aliases", "gm=/gamemode creative|home=/home; /sethome",
			"alias=/command; /another, with | between aliases", MAX_TABLE));

	private final LineQueue queue = new LineQueue(MAX_COMMANDS, GAP);
	private String tableFor = "";
	private Map<String, List<String>> table = Map.of();

	public CommandAliasesModule() {
		super("command_aliases", "Command Aliases", "Your own short commands", Category.ONLINE, Icon.TERMINAL);
	}

	/**
	 * Called with what you typed in the chat window. Returns true if it was one of your aliases, in which case the lines
	 * it stands for are on their way and the typed line must not be sent.
	 */
	public boolean handle(String typed) {
		String text = typed.strip();

		if (!isActive() || !text.startsWith("/")) {
			return false;
		}

		String[] parts = text.substring(1).split("\\s+", 2);
		List<String> commands = table().get(parts[0].toLowerCase(Locale.ROOT));

		if (commands == null) {
			return false;
		}

		if (!queue.isEmpty()) {
			ChatNotice.say("Still sending the last alias", Theme.WARNING);
			return true;
		}

		String arguments = parts.length > 1 ? parts[1].strip() : "";
		commands.forEach(command -> queue.offer(command.replace(ARGUMENTS, arguments).strip(), DELAY));
		return true;
	}

	private Map<String, List<String>> table() {
		String text = aliases.get();

		if (!text.equals(tableFor)) {
			tableFor = text;
			table = parse(text);
		}

		return table;
	}

	/** Entries that don't make sense are left out. */
	private static Map<String, List<String>> parse(String text) {
		Map<String, List<String>> result = new HashMap<>();

		for (String entry : text.split(Pattern.quote(ALIAS_SEPARATOR))) {
			int equals = entry.indexOf('=');

			if (equals <= 0) {
				continue;
			}

			String name = entry.substring(0, equals).strip().toLowerCase(Locale.ROOT);
			List<String> commands = new ArrayList<>(Arrays.stream(entry.substring(equals + 1).split(COMMAND_SEPARATOR))
					.map(String::strip).filter(command -> !command.isEmpty())
					// Only commands, so that nothing is ever said out loud by mistake.
					.filter(command -> command.startsWith("/")).limit(MAX_COMMANDS).toList());

			if (ALIAS_NAME.matcher(name).matches() && !commands.isEmpty()) {
				result.putIfAbsent(name, commands);
			}
		}

		return result;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		queue.tick(player);
	}

	@Override
	protected void onDeactivate() {
		queue.clear();
	}

	@Override
	protected void onWorldLeft() {
		queue.clear();
	}
}
