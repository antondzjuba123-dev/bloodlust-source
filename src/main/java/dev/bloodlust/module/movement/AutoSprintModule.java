package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;

/** Acts as if the sprint key is always held. The game still decides when sprinting is possible. */
public final class AutoSprintModule extends Module {
	public AutoSprintModule() {
		super("auto_sprint", "Auto Sprint", "Sprints as you walk", Category.MOVEMENT, Icon.RABBIT);
		alsoKnownAs("Sprint");
	}
}
