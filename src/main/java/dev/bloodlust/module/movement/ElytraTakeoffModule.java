package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;

/** Jumps and opens the elytra by itself when you take off from the ground. Needs an elytra worn. */
public final class ElytraTakeoffModule extends Module {
	/** Gives up on a jump that never got off the ground. */
	private static final int LONGEST_JUMP = 10;

	public final BooleanSetting jump = add(new BooleanSetting("jump", "Jump for me while sprinting", true));
	public final BooleanSetting firework = add(new BooleanSetting("firework", "Fire a rocket as you take off", false));

	private final FlyModule fly;
	private final AutoFireworkModule autoFirework;
	private boolean wasOnGround;
	private boolean opening;
	private int airTicks;

	public ElytraTakeoffModule(FlyModule fly, AutoFireworkModule autoFirework) {
		super("elytra_takeoff", "Elytra Takeoff", "Open your elytra right after you jump", Category.MOVEMENT,
				Icon.LEAP);
		this.fly = fly;
		this.autoFirework = autoFirework;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		boolean onGround = player.onGround();
		boolean left = wasOnGround && !onGround;
		wasOnGround = onGround;

		if (player.isFallFlying() || fly.isActive() || player.getAbilities().flying || player.isPassenger()
				|| player.isInWater() || player.isInLava() || player.onClimbable()
				|| !LivingEntity.canGlideUsing(player.getItemBySlot(EquipmentSlot.CHEST), EquipmentSlot.CHEST)) {
			opening = false;
			return;
		}

		Input keys = player.input.keyPresses;

		if (onGround) {
			airTicks = 0;

			if (jump.get() && player.isSprinting() && !keys.shift()) {
				player.jumpFromGround();
				opening = true;
			}

			return;
		}

		airTicks++;
		opening |= left && keys.jump();

		if (opening && airTicks > LONGEST_JUMP) {
			opening = false;
		}

		if (opening && player.tryToStartFallFlying()) {
			opening = false;
			player.connection.send(
					new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));

			if (firework.get()) {
				autoFirework.launch(player);
			}
		}
	}

	@Override
	protected void onDeactivate() {
		wasOnGround = false;
		opening = false;
		airTicks = 0;
	}
}
