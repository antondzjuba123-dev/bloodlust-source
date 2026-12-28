package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;

/** Jumps again the moment you land, for as long as you keep moving. Sneaking stops it. */
public final class BunnyHopModule extends Module {
	public final BooleanSetting sprintOnly = add(new BooleanSetting("sprint_only", "Only while sprinting", false));

	private final FlyModule fly;

	public BunnyHopModule(FlyModule fly) {
		super("bunny_hop", "Bunny Hop", "Jumps as you move", Category.MOVEMENT, Icon.HOP);
		this.fly = fly;
	}

	/** Adds the jump key when it is time to jump. */
	public Input apply(Input keys) {
		LocalPlayer player = Minecraft.getInstance().player;

		if (!isActive() || player == null || fly.isActive() || !MoveKeys.isOnFoot(player) || !MoveKeys.isMoving(keys)
				|| keys.shift() || sprintOnly.get() && !player.isSprinting()) {
			return keys;
		}

		return MoveKeys.withJump(keys);
	}
}
