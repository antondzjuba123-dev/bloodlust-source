package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.movement.MoveKeys;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;

/** Holds the sneak key for you, so that you never have to. */
public final class AutoSneakModule extends Module {
	public final BooleanSetting movingOnly = add(new BooleanSetting("moving_only", "Only while moving", false));
	public final BooleanSetting notFlying = add(new BooleanSetting("not_flying", "Not while flying", true));

	public AutoSneakModule() {
		super("auto_sneak", "Auto Sneak", "Keeps sneaking for you", Category.PLAYER, Icon.CROUCH);
		alsoKnownAs("ToggleSneak", "AlwaysSneak");
	}

	/** Adds the sneak key to the ones the player presses. */
	public Input apply(Input keys) {
		LocalPlayer player = Minecraft.getInstance().player;

		// Sneaking on a mount makes you get off it.
		if (!isActive() || player == null || keys.shift() || player.isPassenger()
				|| movingOnly.get() && !MoveKeys.isMoving(keys)
				|| notFlying.get() && (player.getAbilities().flying || player.isFallFlying())) {
			return keys;
		}

		return new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), true, keys.sprint());
	}
}
