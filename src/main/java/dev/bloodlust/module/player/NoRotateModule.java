package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;

/** Keeps looking the same way when the server moves you, for example after a teleport. */
public final class NoRotateModule extends Module {
	public NoRotateModule() {
		super("no_rotate", "No Rotate", "Teleports keep your view", Category.PLAYER, Icon.ANCHOR);
	}
}
