package dev.bloodlust.module;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Turns the player and measures how far they would have to turn. */
public final class Aiming {
	private Aiming() {
	}

	/** Degrees between where the player looks and the middle of an entity. */
	public static double angleTo(LocalPlayer player, Entity entity) {
		Vec3 direction = entity.getBoundingBox().getCenter().subtract(player.getEyePosition()).normalize();
		return Math.toDegrees(Math.acos(Math.clamp(direction.dot(player.getLookAngle()), -1, 1)));
	}

	public static float yawTo(Vec3 direction) {
		return (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
	}

	public static float pitchTo(Vec3 direction) {
		return (float) -Math.toDegrees(Math.atan2(direction.y, direction.horizontalDistance()));
	}

	/** Turns the view part of the way to this direction. 1 is all the way. */
	public static void turn(LocalPlayer player, Vec3 direction, float share) {
		player.setYRot(player.getYRot() + Mth.wrapDegrees(yawTo(direction) - player.getYRot()) * share);
		player.setXRot(Math.clamp(player.getXRot() + (pitchTo(direction) - player.getXRot()) * share, -90, 90));
	}
}
