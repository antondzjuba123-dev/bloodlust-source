package dev.bloodlust.module.world;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.waypoints.TrackedWaypoint;
import org.jspecify.annotations.Nullable;

/** Another player, and what the server says about where they are. */
public sealed interface FoundPlayer {
	PlayerInfo info();

	/** Blocks between you and them. Infinite if only the direction is known. */
	double distance(LocalPlayer player);

	/** How far to turn to face them, in degrees. Positive is to the right. */
	double turn(Camera camera, float partialTick);

	/** The player in the world, or null if they are too far away to be loaded. */
	default @Nullable AbstractClientPlayer entity() {
		return null;
	}

	default String name() {
		return info().getProfile().name();
	}

	/** Close enough for the server to send the player itself, so everything is exact. */
	record InView(PlayerInfo info, AbstractClientPlayer entity) implements FoundPlayer {
		@Override
		public double distance(LocalPlayer player) {
			return player.distanceTo(entity);
		}

		@Override
		public double turn(Camera camera, float partialTick) {
			Vec3 way = entity.getPosition(partialTick).subtract(camera.position());
			return Mth.degreesDifference(camera.yaw(), (float) Math.toDegrees(Math.atan2(-way.x, way.z)));
		}
	}

	/** Known from the game's locator bar: the chunk they are in or, from 332 blocks on, just the direction. */
	record OnLocatorBar(PlayerInfo info, TrackedWaypoint signal) implements FoundPlayer {
		@Override
		public double distance(LocalPlayer player) {
			return Math.sqrt(signal.distanceSquared(player));
		}

		@Override
		public double turn(Camera camera, float partialTick) {
			return signal.yawAngleToCamera(camera.entity().level(), camera, entity -> partialTick);
		}
	}
}
