package dev.bloodlust.gui;

import dev.bloodlust.command.CommandPrefix;
import dev.bloodlust.gui.render.Palette;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.Setting;
import java.util.List;

/** How the menu and the panels on screen look and sound. Saved next to the modules. */
public final class Appearance {
	private static final int FULL_CIRCLE = 360;

	public final ModeSetting<Palette> palette = new ModeSetting<>("palette", "Accent colour", Palette.BLOODLUST);
	public final NumberSetting firstHue = new NumberSetting("first_hue", "First colour", 260, 0, FULL_CIRCLE, 1, "");
	public final NumberSetting secondHue = new NumberSetting("second_hue", "Second colour", 184, 0, FULL_CIRCLE, 1, "");
	public final NumberSetting strength = new NumberSetting("strength", "Strength", 100, 0, 100, 1, "%");

	public final ModeSetting<InterfaceSize> size = new ModeSetting<>("size", "Size", InterfaceSize.NORMAL);
	public final ModeSetting<FontChoice> font = new ModeSetting<>("font", "Font", FontChoice.BLOODLUST);
	public final NumberSetting darkness = new NumberSetting("darkness", "Darken the world behind the menu", 56, 0, 100, 1, "%");
	public final BooleanSetting blur = new BooleanSetting("blur", "Blur the world behind the menu", true);

	/** The way the menu opens. The buttons that change between the two views set this as well. */
	public final BooleanSetting floatingPanels = new BooleanSetting("floating_panels", "Open the menu as floating panels", false);

	public final BooleanSetting notifications = new BooleanSetting("notifications", "Show notifications", true);
	public final NumberSetting notificationTime =
			new NumberSetting("notification_time", "How long messages stay", 1, 0.5, 4, 0.5, "x");

	public final BooleanSetting sounds = new BooleanSetting("sounds", "Click sounds", true);
	public final BooleanSetting toggleSound = new BooleanSetting("toggle_sound", "Sound when a key switches a module", false);
	public final ModeSetting<ClickSound> clickSound = new ModeSetting<>("click_sound", "Which sound", ClickSound.CLICK);
	public final NumberSetting volume = new NumberSetting("volume", "Volume", 50, 0, 100, 1, "%");

	public final ModeSetting<CommandPrefix> commands =
			new ModeSetting<>("commands", "A chat message is a command if it starts with a", CommandPrefix.DOT);

	public Appearance() {
		firstHue.showWhen(this::hasOwnColours);
		secondHue.showWhen(this::hasOwnColours);
		strength.showWhen(this::hasOwnColours);
		clickSound.showWhen(this::hasSounds);
		volume.showWhen(this::hasSounds);
	}

	private boolean hasOwnColours() {
		return palette.get() == Palette.CUSTOM;
	}

	private boolean hasSounds() {
		return sounds.get() || toggleSound.get();
	}

	/** The player's own accent colours at position {@code t}, from 0 to 1. */
	public int ownColour(float t) {
		return Theme.mix(light(firstHue), light(secondHue), t);
	}

	private int light(NumberSetting hue) {
		return Theme.light(hue.get().floatValue() / FULL_CIRCLE, strength.get().floatValue() / 100);
	}

	public List<Setting<?>> all() {
		return List.of(palette, firstHue, secondHue, strength, size, font, darkness, blur, floatingPanels,
				notifications, notificationTime, sounds, toggleSound, clickSound, volume, commands);
	}
}
