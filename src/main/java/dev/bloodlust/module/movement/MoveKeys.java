package dev.bloodlust.module.movement;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/** Small helpers for modules that press the movement keys themselves. */
public final class MoveKeys {
	private MoveKeys() {
	}

	/** The direction the game derives from the keys: x is left, y is forward. */
	public static Vec2 direction(Input keys) {
		return new Vec2(axis(keys.left(), keys.right()), axis(keys.forward(), keys.backward())).normalized();
	}

	public static boolean isMoving(Input keys) {
		return keys.forward() != keys.backward() || keys.left() != keys.right();
	}

	/** Where the keys lead in the world, with a length of 1, or zero if the player does not want to move. */
	static Vec3 heading(LocalPlayer player, Input keys) {
		Vec2 wanted = direction(keys);
		double yaw = Math.toRadians(player.getYRot());
		return new Vec3(Math.cos(yaw) * wanted.x - Math.sin(yaw) * wanted.y, 0,
				Math.sin(yaw) * wanted.x + Math.cos(yaw) * wanted.y);
	}

	/** Whether the player stands on something and would jump off it the normal way. */
	static boolean isOnFoot(LocalPlayer player) {
		return player.onGround() && !player.getAbilities().flying && !player.isPassenger() && !player.isInWater()
				&& !player.isInLava();
	}

	static Input withJump(Input keys) {
		return new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), true, keys.shift(), keys.sprint());
	}

	private static float axis(boolean positive, boolean negative) {
		return (positive ? 1 : 0) - (negative ? 1 : 0);
	}
}
