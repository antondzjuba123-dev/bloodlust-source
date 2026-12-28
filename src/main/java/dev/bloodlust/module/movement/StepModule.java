package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;

/** Walks up whole blocks the way the game already walks up slabs. Sneaking keeps the normal height. */
public final class StepModule extends Module {
	public final NumberSetting height = add(new NumberSetting("height", "Height", 1, 1, 3, 0.5, " blocks"));

	public StepModule() {
		super("step", "Step", "Walk up whole blocks", Category.MOVEMENT, Icon.CHEVRONS_UP);
	}

	public float apply(LocalPlayer player, float normal) {
		return isActive() && !player.isShiftKeyDown() ? Math.max(normal, height.get().floatValue()) : normal;
	}
}
