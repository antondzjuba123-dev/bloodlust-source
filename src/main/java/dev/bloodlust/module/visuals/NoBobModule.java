package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;

/** Keeps the camera and your hand still while you walk and turn. Your own game options are left alone. */
public final class NoBobModule extends Module {
	public final BooleanSetting view = add(new BooleanSetting("view", "Stop view bobbing", true));
	public final BooleanSetting hand = add(new BooleanSetting("hand", "Stop hand sway", true));

	public NoBobModule() {
		super("no_bob", "No Bob", "Stops the camera and hand from swaying", Category.VISUALS, Icon.FOOTPRINTS);
		alsoKnownAs("NoViewBobbing", "NoSway", "NoHandSway");
	}

	/** Whether the bobbing of the camera and of the hand while you walk is switched off. */
	public boolean stopsBobbing() {
		return isActive() && view.get();
	}

	/** Whether the hand stays put when you turn. */
	public boolean stopsSway() {
		return isActive() && hand.get();
	}
}
