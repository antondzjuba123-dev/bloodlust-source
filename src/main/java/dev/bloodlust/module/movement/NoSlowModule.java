package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;

/** Keeps your normal speed where the game would slow you down. */
public final class NoSlowModule extends Module {
	public final BooleanSetting items = add(new BooleanSetting("items", "While using items", true));
	public final BooleanSetting webs = add(new BooleanSetting("webs", "Cobwebs and bushes", true));
	public final BooleanSetting ground = add(new BooleanSetting("ground", "Soul sand and honey", true));

	public NoSlowModule() {
		super("no_slow", "No Slow", "Nothing slows you down", Category.MOVEMENT, Icon.SNAIL);
		alsoKnownAs("NoWeb");
	}

	/** Eating, drinking, blocking and drawing a bow. */
	public boolean ignoresItems() {
		return isActive() && items.get();
	}

	/** Blocks that hold on to you while you are inside them. */
	public boolean ignoresWebs() {
		return isActive() && webs.get();
	}

	/** Blocks that slow you down while you stand on them. */
	public boolean ignoresGround() {
		return isActive() && ground.get();
	}
}
