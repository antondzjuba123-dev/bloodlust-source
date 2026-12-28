package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;

/** Keeps you where you are when something other than a hit would move you. */
public final class NoPushModule extends Module {
	public final BooleanSetting players = add(new BooleanSetting("players", "By other players", true));
	public final BooleanSetting currents = add(new BooleanSetting("currents", "By flowing water", true));
	public final BooleanSetting blocks = add(new BooleanSetting("blocks", "Out of blocks", true));

	public NoPushModule() {
		super("no_push", "No Push", "Nothing shoves you around", Category.MOVEMENT, Icon.HAND);
	}

	public boolean ignoresPlayers() {
		return isActive() && players.get();
	}

	public boolean ignoresCurrents() {
		return isActive() && currents.get();
	}

	public boolean ignoresBlocks() {
		return isActive() && blocks.get();
	}
}
