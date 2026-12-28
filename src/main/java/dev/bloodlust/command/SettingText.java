package dev.bloodlust.command;

import dev.bloodlust.module.Names;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.Labeled;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.OptionSetting;
import dev.bloodlust.setting.Setting;
import dev.bloodlust.setting.TextSetting;
import java.util.Locale;
import java.util.stream.Collectors;

/** Settings as text that you can read and type. */
final class SettingText {
	private static final String NOTHING = "nothing";

	private SettingText() {
	}

	static String read(Setting<?> setting) {
		return switch (setting) {
			case NumberSetting number -> number.display();
			case BooleanSetting toggle -> toggle.get() ? "on" : "off";
			case ModeSetting<?> mode -> selected(mode);
			case MultiSetting<?> multi -> selected(multi);
			case TextSetting text -> text.isBlank() ? NOTHING : text.get();
			default -> setting.toJson().toString();
		};
	}

	/** With several choices, this adds one or takes it away again. */
	static void write(Setting<?> setting, String text) {
		if (text.equalsIgnoreCase("default")) {
			setting.reset();
			return;
		}

		switch (setting) {
			case NumberSetting number -> number.set(parseNumber(text));
			case BooleanSetting toggle -> toggle.set(parseSwitch(text));
			case ModeSetting<?> mode -> choose(mode, text);
			case MultiSetting<?> multi -> choose(multi, text);
			case TextSetting line -> line.set(text);
			default -> throw new CommandException("This one can only be changed in the menu");
		}
	}

	static double parseNumber(String text) {
		double number;

		try {
			number = Double.parseDouble(text.replace(',', '.'));
		} catch (NumberFormatException e) {
			number = Double.NaN;
		}

		if (!Double.isFinite(number)) {
			throw new CommandException(text + " is not a number");
		}

		return number;
	}

	static boolean parseSwitch(String text) {
		return switch (text.toLowerCase(Locale.ROOT)) {
			case "on", "true", "yes" -> true;
			case "off", "false", "no" -> false;
			default -> throw new CommandException("Say on or off, not " + text);
		};
	}

	private static <E extends Enum<E> & Labeled> String selected(OptionSetting<E> setting) {
		String labels = setting.options().stream().filter(setting::isSelected).map(Labeled::label)
				.collect(Collectors.joining(", "));
		return labels.isEmpty() ? NOTHING : labels;
	}

	private static <E extends Enum<E> & Labeled> void choose(OptionSetting<E> setting, String text) {
		for (E option : setting.options()) {
			if (Names.same(option.label(), text) || Names.same(option.name(), text)) {
				setting.choose(option);
				return;
			}
		}

		throw new CommandException("Choose one of these: "
				+ setting.options().stream().map(Labeled::label).collect(Collectors.joining(", ")));
	}
}
