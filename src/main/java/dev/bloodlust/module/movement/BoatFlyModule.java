package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.Vec3;

/** Flies the boat you row: it follows your view, jump rises and sprint sinks. Sneaking still gets you out. */
public final class BoatFlyModule extends Module {
	private static final double TICKS_PER_SECOND = 20;
	/** What a boat loses every tick before it moves. */
	private static final double GRAVITY = 0.04;
	private static final double DRAG = 0.9;

	public final NumberSetting speed = add(new NumberSetting("speed", "Speed", 15, 5, 50, 1, " blocks/s"));
	public final NumberSetting climb = add(new NumberSetting("climb", "Climb speed", 8, 1, 30, 1, " blocks/s"));

	public BoatFlyModule() {
		super("boat_fly", "Boat Fly", "Take off in a boat", Category.MOVEMENT, Icon.BOAT);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (!(player.getVehicle() instanceof AbstractBoat boat) || boat.getControllingPassenger() != player) {
			return;
		}

		Input keys = player.input.keyPresses;
		double up = (keys.jump() ? climb.get() : 0) - (keys.sprint() ? climb.get() : 0);
		Vec3 ahead = MoveKeys.heading(player, keys).scale(speed.get() / TICKS_PER_SECOND / DRAG);
		boat.setYRot(player.getYRot());
		boat.setDeltaMovement(ahead.x, up / TICKS_PER_SECOND + GRAVITY, ahead.z);
	}
}
