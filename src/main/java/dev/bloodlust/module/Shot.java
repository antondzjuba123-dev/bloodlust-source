package dev.bloodlust.module;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ExperienceBottleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.WindChargeItem;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * How something flies once it is thrown or shot.
 *
 * @param power speed at the start, in blocks per tick
 * @param lift degrees added to the pitch; potions are thrown a little upwards
 * @param gravity speed lost downwards every tick
 * @param waterDrag share of the speed that is left after a tick in water
 * @param arrow arrows move before gravity acts on them, thrown items move after
 */
public record Shot(double power, float lift, double gravity, double waterDrag, boolean arrow) {
	/** Shots leave the player this far below the eyes. */
	public static final double BELOW_EYES = 0.1;

	private static final double AIR_DRAG = 0.99;
	private static final double ARROW_GRAVITY = 0.05;
	private static final double ARROW_SPEED = 3;
	private static final double CROSSBOW_SPEED = 3.15;
	private static final double MIN_BOW_POWER = 0.1;
	private static final int TRIDENT_CHARGE_TICKS = 10;

	/** What would leave this hand right now, or null if nothing would. */
	public static @Nullable Shot of(LocalPlayer player, ItemStack stack) {
		boolean using = player.isUsingItem() && player.getUseItem() == stack;

		return switch (stack.getItem()) {
			case BowItem bow -> {
				float pull = using ? BowItem.getPowerForTime(player.getTicksUsingItem()) : 0;
				yield pull >= MIN_BOW_POWER ? arrow(pull * ARROW_SPEED, 0.6) : null;
			}
			case CrossbowItem crossbow -> {
				ChargedProjectiles loaded = stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
				yield loaded.isEmpty() || loaded.contains(Items.FIREWORK_ROCKET) ? null : arrow(CROSSBOW_SPEED, 0.6);
			}
			case TridentItem trident -> using && player.getTicksUsingItem() >= TRIDENT_CHARGE_TICKS
					&& EnchantmentHelper.getTridentSpinAttackStrength(stack, player) == 0 ? arrow(2.5, 0.99) : null;
			case SnowballItem snowball -> thrown(1.5, 0, 0.03);
			case EggItem egg -> thrown(1.5, 0, 0.03);
			case EnderpearlItem pearl -> thrown(1.5, 0, 0.03);
			case ThrowablePotionItem potion -> thrown(0.5, -20, 0.05);
			case ExperienceBottleItem bottle -> thrown(0.7, -20, 0.07);
			case WindChargeItem charge -> new Shot(1.5, 0, 0, 1, false);
			default -> null;
		};
	}

	private static Shot arrow(double power, double waterDrag) {
		return new Shot(power, 0, ARROW_GRAVITY, waterDrag, true);
	}

	private static Shot thrown(double power, float lift, double gravity) {
		return new Shot(power, lift, gravity, 0.8, false);
	}

	/** Velocity in the first tick, when looking this way. The game adds the player's own movement to it. */
	public Vec3 start(LocalPlayer player, float yaw, float pitch) {
		double turned = Math.toRadians(yaw);
		double tilted = Math.toRadians(pitch);
		Vec3 direction = new Vec3(-Math.sin(turned) * Math.cos(tilted), -Math.sin(Math.toRadians(pitch + lift)),
				Math.cos(turned) * Math.cos(tilted));
		Vec3 carried = player.getKnownMovement();
		return direction.normalize().scale(power).add(carried.x, player.onGround() ? 0 : carried.y, carried.z);
	}

	public Vec3 beforeMove(Vec3 velocity, boolean inWater) {
		return arrow ? velocity : slow(velocity.add(0, -gravity, 0), inWater);
	}

	public Vec3 afterMove(Vec3 velocity, boolean inWater) {
		return arrow ? slow(velocity, inWater).add(0, -gravity, 0) : velocity;
	}

	private Vec3 slow(Vec3 velocity, boolean inWater) {
		return gravity == 0 ? velocity : velocity.scale(inWater ? waterDrag : AIR_DRAG);
	}
}
