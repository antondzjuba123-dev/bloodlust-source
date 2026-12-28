package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.combat.TargetKind;
import dev.bloodlust.setting.NumberSetting;
import java.util.EnumSet;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Draws simple bones through walls, for players and for mobs that are built like them. */
public final class SkeletonsModule extends Module {
	/** One pixel of the model in blocks. Players are drawn a little smaller than mobs. */
	private static final double PIXEL = 1 / 16.0;
	private static final double PLAYER_SIZE = 0.9375;
	/** The same numbers the game uses to swing arms and legs. */
	private static final float SWING_SPEED = 0.6662F;
	private static final float LEG_SWING = 1.4F;
	private static final float SITTING = -1.4F;
	/** How far behind the camera somebody has to be until no part of them can be on the screen. */
	private static final double BEHIND = 3;

	public final MobFilter filter = new MobFilter(EnumSet.of(TargetKind.PLAYERS, TargetKind.HOSTILE));
	public final NumberSetting width = new NumberSetting("width", "Line", 2, 1, 5, 0.5, "");

	public SkeletonsModule() {
		super("skeletons", "Skeletons", "Shows bones through walls", Category.VISUALS, Icon.BONE);
		alsoKnownAs("SkeletonESP");
		add(filter.kinds);
		add(filter.range);
		add(width);
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		if (!(player.level() instanceof ClientLevel level)) {
			return;
		}

		Vec3 eye = camera.position();
		Vec3 ahead = new Vec3(camera.forwardVector());

		for (Entity entity : level.entitiesForRendering()) {
			int color = filter.colorOf(entity);

			if (color != MobFilter.NONE && entity instanceof LivingEntity living && hasBones(living)
					&& entity.position().subtract(eye).dot(ahead) > -BEHIND) {
				draw(new Body(living, partialTick), living, color, partialTick);
			}
		}
	}

	private static boolean hasBones(LivingEntity entity) {
		return (entity.getPose() == Pose.STANDING || entity.getPose() == Pose.CROUCHING) && !entity.isBaby()
				&& (entity instanceof Player || entity instanceof Zombie || entity instanceof AbstractSkeleton
						|| entity instanceof AbstractPiglin);
	}

	private void draw(Body body, LivingEntity entity, int color, float partialTick) {
		boolean crouching = entity.isCrouching();
		float phase = entity.walkAnimation.position(partialTick) * SWING_SPEED;
		float strength = Math.min(1, entity.walkAnimation.speed(partialTick));
		float swing = Mth.cos(phase) * strength;
		boolean armsUp = entity instanceof Zombie;
		float leg = entity.isPassenger() ? SITTING : swing * LEG_SWING;
		float otherLeg = entity.isPassenger() ? SITTING : -swing * LEG_SWING;

		double hipsHeight = crouching ? 10 : 12;
		double hipsAhead = crouching ? -4 : 0;
		double neckHeight = crouching ? 18 : 24;
		double shoulders = neckHeight - 2;
		Vec3 hips = body.at(0, hipsHeight, hipsAhead);
		Vec3 neck = body.at(0, neckHeight, 0);

		line(hips, neck, color);
		line(neck, body.at(0, neckHeight + 6, 0), color);
		line(body.at(-5, shoulders, 0), body.at(5, shoulders, 0), color);
		line(body.at(-2, hipsHeight, hipsAhead), body.at(2, hipsHeight, hipsAhead), color);
		limb(body, 5, shoulders, 0, 10, armsUp ? -Mth.HALF_PI : -swing, color);
		limb(body, -5, shoulders, 0, 10, armsUp ? -Mth.HALF_PI : swing, color);
		limb(body, 2, hipsHeight, hipsAhead, hipsHeight, leg, color);
		limb(body, -2, hipsHeight, hipsAhead, hipsHeight, otherLeg, color);
	}

	/** @param angle how far the limb swings back, in radians */
	private void limb(Body body, double right, double height, double ahead, double length, float angle, int color) {
		line(body.at(right, height, ahead),
				body.at(right, height - length * Mth.cos(angle), ahead - length * Mth.sin(angle)), color);
	}

	private void line(Vec3 from, Vec3 to, int color) {
		Gizmos.line(from, to, color, width.get().floatValue()).setAlwaysOnTop();
	}

	/** Turns positions on the model, in its pixels, into positions in the world. */
	private static final class Body {
		private final Vec3 feet;
		private final Vec3 forward;
		private final Vec3 right;
		private final double scale;

		Body(LivingEntity entity, float partialTick) {
			double yaw = Math.toRadians(Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot));
			this.feet = entity.getPosition(partialTick);
			this.forward = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
			this.right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
			this.scale = PIXEL * entity.getScale() * (entity instanceof Player ? PLAYER_SIZE : 1);
		}

		Vec3 at(double toTheRight, double height, double ahead) {
			return feet.add(right.scale(toTheRight * scale)).add(forward.scale(ahead * scale)).add(0, height * scale, 0);
		}
	}
}
