package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;

/** Holds the forward key for you, also while a menu is open. The back key still stops you. */
public final class AutoWalkModule extends Module {
	public final BooleanSetting jump = add(new BooleanSetting("jump", "Jump and swim up", true));

	public AutoWalkModule() {
		super("auto_walk", "Auto Walk", "Keeps walking forward", Category.MOVEMENT, Icon.FOOTPRINTS);
	}

	/** Adds the keys this module holds down to the ones the player presses. */
	public Input apply(Input keys) {
		LocalPlayer player = Minecraft.getInstance().player;

		if (!isActive() || player == null) {
			return keys;
		}

		boolean hop = jump.get() && !player.getAbilities().flying
				&& (player.isInWater() || player.horizontalCollision && player.onGround());
		return new Input(true, keys.backward(), keys.left(), keys.right(), keys.jump() || hop, keys.shift(), keys.sprint());
	}
}
