package dev.bloodlust.command;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.PeopleStore;
import dev.bloodlust.config.ProfileStore;
import dev.bloodlust.config.Relation;
import dev.bloodlust.gui.ClickGuiScreen;
import dev.bloodlust.gui.HudEditScreen;
import dev.bloodlust.gui.component.KeyRow;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.hud.HudLayout;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.ModuleManager;
import dev.bloodlust.module.Names;
import dev.bloodlust.module.online.ChatLine;
import dev.bloodlust.setting.Setting;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Everything you can type in the chat to control Bloodlust. These lines are not sent to the server. */
public final class Commands {
	private static final int MAX_WAYPOINT_NAME = 32;
	/** Scripts rest this long after everything they send, so that they can't flood the chat. */
	private static final double SECONDS_BETWEEN_LINES = 1;

	private final ModuleManager modules;
	private final PeopleStore people;
	private final ProfileStore profiles;
	private final HudLayout hudLayout;
	private final Scripts scripts;
	private final Map<String, Command> commands = new LinkedHashMap<>();
	/** The chat window closes itself right after a command, so a new screen has to wait for the next tick. */
	private @Nullable Supplier<Screen> nextScreen;

	public Commands(ModuleManager modules, PeopleStore people, ProfileStore profiles, HudLayout hudLayout, Path scriptFolder) {
		this.modules = modules;
		this.people = people;
		this.profiles = profiles;
		this.hudLayout = hudLayout;
		this.scripts = new Scripts(scriptFolder);

		add("help", "", "Shows this list", arguments -> help());
		add("toggle", "<module> [on/off]", "Switches a module", this::toggle);
		add("set", "<module> [setting] [value]", "Shows or changes settings", this::set);
		add("bind", "<module> [key/none]", "Puts a module on a key", this::bind);
		add("list", "", "Shows what is switched on", arguments -> list("Switched on",
				modules.enabled().stream().map(Module::name).toList()));
		add("panic", "", "Switches everything off", arguments -> switchAllOff());
		add("friend", "[name]", "Adds or removes a friend", arguments -> change(arguments, Relation.FRIEND));
		add("target", "[name]", "Adds or removes a target", arguments -> change(arguments, Relation.TARGET));
		add("waypoint", "<name>", "Saves the place where you are", this::addWaypoint);
		add("profile", "[name] or save <name>", "Loads or saves a profile", this::profile);
		add("server", "", "Opens your server list", arguments -> nextScreen = modules.serverSwitcher::createScreen);
		add("menu", "", "Opens the menu", arguments -> nextScreen = () -> new ClickGuiScreen(modules));
		add("hud", "", "Lets you move the panels on screen", arguments -> nextScreen = () -> new HudEditScreen(hudLayout, null));
		add("scripts", "", "Shows your scripts and opens their folder", arguments -> {
			scripts.openFolder();
			list("Your scripts", scripts.names());
		});
		add("run", "<script>", "Starts a script", arguments -> scripts.start(arguments.rest()));
		add("stop", "", "Stops the script", arguments -> say(scripts.stop() ? "Stopped" : "No script is running"));
		add("wait", "<seconds>", "Makes a script wait", arguments ->
				scripts.waitFor(SettingText.parseNumber(arguments.next("number of seconds"))));
		add("say", "<text>", "Sends any chat message", arguments -> send(arguments.rest()));
	}

	private void add(String name, String usage, String description, Command.Action action) {
		commands.put(name, new Command(name, usage, description, action));
	}

	private static String prefix() {
		return Bloodlust.appearance().commands.get().text;
	}

	/** Runs a chat line if it is a command. Returns false if it is an ordinary message, such as "...". */
	public boolean handle(String line) {
		String prefix = prefix();
		String text = line.strip();

		if (prefix.isEmpty() || !text.startsWith(prefix) || text.length() == prefix.length()
				|| !Character.isLetter(text.charAt(prefix.length()))) {
			return false;
		}

		run(text.substring(prefix.length()));
		return true;
	}

	/** Runs a line of a script. Returns false if it did not work. */
	boolean runLine(String line) {
		if (line.startsWith("/")) {
			send(line);
			return true;
		}

		String prefix = prefix();
		return run(line.startsWith(prefix) ? line.substring(prefix.length()) : line);
	}

	private boolean run(String text) {
		String[] parts = text.strip().split("\\s+", 2);

		try {
			Command command = commands.get(parts[0].toLowerCase(Locale.ROOT));

			if (command == null) {
				throw new CommandException("There is no command called " + parts[0] + ". Type " + prefix() + "help for a list");
			}

			command.action().run(new Arguments(parts.length > 1 ? parts[1] : ""));
			return true;
		} catch (CommandException e) {
			print(e.getMessage(), Theme.WARNING);
			return false;
		}
	}

	public void tick(Minecraft minecraft) {
		if (minecraft.player == null) {
			nextScreen = null;
		} else if (nextScreen != null && minecraft.screen == null) {
			Screen screen = nextScreen.get();
			nextScreen = null;
			minecraft.setScreen(screen);
		}

		scripts.tick(minecraft.player, this);
	}

	private void help() {
		String prefix = prefix();
		say("What you can type:");
		commands.values().forEach(command -> print(
				prefix + (command.name() + " " + command.usage()).strip() + ": " + command.description(), Theme.TEXT_MUTED));
	}

	private void toggle(Arguments arguments) {
		Module module = arguments.named("module", modules::find);
		boolean on = arguments.isEmpty() ? !module.isEnabled() : SettingText.parseSwitch(arguments.rest());
		module.setEnabled(on);
		Bloodlust.saveConfig();
		say(module.name() + " is " + (on ? "on" : "off"));
	}

	private void switchAllOff() {
		modules.enabled().forEach(module -> module.setEnabled(false));
		Bloodlust.saveConfig();
		say("Everything is off");
	}

	private void set(Arguments arguments) {
		Module module = arguments.named("module", modules::find);

		if (arguments.isEmpty()) {
			say(module.settings().isEmpty() ? module.name() + " has no settings" : module.name() + ":");
			module.settings().forEach(setting -> print(describe(setting), Theme.TEXT_MUTED));
			return;
		}

		Setting<?> setting = arguments.named("setting", name -> module.settings().stream()
				.filter(it -> Names.same(it.name(), name) || Names.same(it.id(), name)).findFirst());

		if (!arguments.isEmpty()) {
			SettingText.write(setting, arguments.rest());
			Bloodlust.saveConfig();
		}

		say(module.name() + ", " + describe(setting));
	}

	private static String describe(Setting<?> setting) {
		return setting.name() + ": " + SettingText.read(setting);
	}

	private void bind(Arguments arguments) {
		Module module = arguments.named("module", modules::find);

		if (!arguments.isEmpty()) {
			module.setKey(keyCalled(arguments.rest()));
			Bloodlust.saveConfig();
		}

		say(module.key() == Module.NO_KEY ? module.name() + " has no key"
				: module.name() + " is on the key " + KeyRow.nameOf(module.key()));
	}

	/** Takes the names the game uses in its options file, such as "r", "f6" or "left shift". */
	private static int keyCalled(String name) {
		if (name.equalsIgnoreCase("none")) {
			return Module.NO_KEY;
		}

		int key;

		try {
			key = InputConstants.getKey("key.keyboard." + name.toLowerCase(Locale.ROOT).replace(' ', '.')).getValue();
		} catch (IllegalArgumentException e) {
			throw new CommandException("There is no key called " + name);
		}

		if (key == Bloodlust.GUI_KEY) {
			throw new CommandException("That key opens the menu");
		}

		return key;
	}

	private void change(Arguments arguments, Relation relation) {
		if (arguments.isEmpty()) {
			list("Your " + relation.label().toLowerCase(Locale.ROOT) + "s", people.all().stream()
					.filter(person -> person.relation() == relation).map(PeopleStore.Person::name).toList());
			return;
		}

		String name = arguments.next("name");

		if (people.relationOf(name) == relation) {
			people.remove(name);
			say(name + " is off the list");
		} else {
			people.set(name, relation);
			say(name + " is a " + relation.label().toLowerCase(Locale.ROOT) + " now");
		}
	}

	private void addWaypoint(Arguments arguments) {
		LocalPlayer player = Minecraft.getInstance().player;
		String name = arguments.rest();

		if (name.isEmpty() || name.length() > MAX_WAYPOINT_NAME) {
			throw new CommandException("Give it a name of up to " + MAX_WAYPOINT_NAME + " letters");
		}

		if (player != null) {
			modules.waypoints.addHere(player, name);
			say("Saved this place as " + name);
		}
	}

	private void profile(Arguments arguments) {
		profiles.refresh();

		if (arguments.isEmpty()) {
			list("Your profiles", profiles.names());
		} else if (arguments.take("save")) {
			String name = arguments.rest();

			if (!ProfileStore.isValidName(name)) {
				throw new CommandException("Use letters, numbers, spaces, - and _ for the name");
			}

			profiles.save(name);
			say("Saved the profile " + name);
		} else {
			String name = arguments.rest();
			String known = profiles.names().stream().filter(name::equalsIgnoreCase).findFirst()
					.orElseThrow(() -> new CommandException("There is no profile called " + name));

			if (!profiles.load(known)) {
				throw new CommandException("Could not read that profile");
			}

			say("Loaded the profile " + known);
		}
	}

	private void send(String text) {
		LocalPlayer player = Minecraft.getInstance().player;

		if (player != null) {
			ChatLine.send(player, text);
			scripts.waitFor(SECONDS_BETWEEN_LINES);
		}
	}

	private static void list(String title, List<String> names) {
		say(title + ": " + (names.isEmpty() ? "none" : String.join(", ", names)));
	}

	private static void say(String text) {
		print(text, Theme.TEXT);
	}

	/** Only you can see this. */
	private static void print(String text, int color) {
		Minecraft.getInstance().gui.getChat().addMessage(Component.literal("Bloodlust ").withColor(Theme.primary() & 0xFFFFFF)
				.append(Component.literal(text).withColor(color & 0xFFFFFF)));
	}
}
