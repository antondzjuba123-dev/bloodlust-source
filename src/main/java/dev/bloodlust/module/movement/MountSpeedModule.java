package dev.bloodlust.module.movement;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.Strider;
import org.jspecify.annotations.Nullable;

/**
 * Speeds up the horse, donkey, camel, pig or strider you ride. The game lets the rider decide where a mount goes, so
 * the faster walking speed only has to be set on your side. A strict server may still pull you back.
 */
public final class MountSpeedModule extends Module {
	private static final Identifier BOOST = Bloodlust.id("mount_speed");

	public final NumberSetting multiplier = add(new NumberSetting("multiplier", "Speed", 1.6, 1, 4, 0.1, "x"));
	public final BooleanSetting movingOnly = add(new BooleanSetting("moving_only", "Only while moving", true));

	private @Nullable LivingEntity boosted;

	public MountSpeedModule() {
		super("mount_speed", "Mount Speed", "Ride faster", Category.MOVEMENT, Icon.RABBIT);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		LivingEntity mount = steeredMount(player);
		boolean wanted = mount != null && (!movingOnly.get() || MoveKeys.isMoving(player.input.keyPresses));

		if (boosted != null && (!wanted || boosted != mount)) {
			release();
		}

		if (wanted) {
			boost(mount);
		}
	}

	@Override
	protected void onDeactivate() {
		release();
	}

	@Override
	protected void onWorldLeft() {
		boosted = null;
	}

	private static @Nullable LivingEntity steeredMount(LocalPlayer player) {
		Entity vehicle = player.getVehicle();
		boolean supported = vehicle instanceof AbstractHorse || vehicle instanceof Pig || vehicle instanceof Strider;
		return supported && vehicle.getControllingPassenger() == player ? (LivingEntity) vehicle : null;
	}

	private void boost(LivingEntity mount) {
		AttributeInstance speed = mount.getAttribute(Attributes.MOVEMENT_SPEED);

		if (speed == null) {
			return;
		}

		double extra = multiplier.get() - 1;
		AttributeModifier current = speed.getModifier(BOOST);

		// The server may send the mount's attributes again, which would wipe the change.
		if (current == null || current.amount() != extra) {
			speed.addOrUpdateTransientModifier(
					new AttributeModifier(BOOST, extra, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}

		boosted = mount;
	}

	private void release() {
		if (boosted != null) {
			AttributeInstance speed = boosted.getAttribute(Attributes.MOVEMENT_SPEED);

			if (speed != null) {
				speed.removeModifier(BOOST);
			}
		}

		boosted = null;
	}
}
