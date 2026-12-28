package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Raises your shield while something dangerous is close, and lowers it again to let you attack. */
public final class AutoShieldModule extends Module {
	private static final double PROJECTILE_RANGE = 12;
	/** How directly something has to fly at you, as the cosine of the angle. */
	private static final double HEADING_FOR_YOU = 0.9;
	private static final double SLOWEST = 0.1;

	public final NumberSetting range = add(new NumberSetting("range", "Raise it within", 5, 2, 12, 0.5, " blocks"));
	public final BooleanSetting projectiles = add(new BooleanSetting("projectiles", "Against arrows", true));
	public final TargetRules rules = new TargetRules();

	private final KillAuraModule killAura;
	private final TriggerBotModule triggerBot;
	private boolean blocking;

	public AutoShieldModule(KillAuraModule killAura, TriggerBotModule triggerBot) {
		super("auto_shield", "Auto Shield", "Raises your shield in time", Category.COMBAT, Icon.SHIELD_CHECK);
		alsoKnownAs("AutoBlock");
		this.killAura = killAura;
		this.triggerBot = triggerBot;
		add(rules.kinds);
		add(rules.needsSight);
	}

	/** While this is true the game must not lower the shield just because the use button is up. */
	public boolean isBlocking() {
		return blocking && isActive();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.gameMode == null) {
			return;
		}

		boolean wanted = minecraft.screen == null && !wantsToAttack(minecraft, player) && isInDanger(player);

		if (blocking && !player.isUsingItem()) {
			blocking = false;
		}

		if (blocking && !wanted) {
			blocking = false;
			minecraft.gameMode.releaseUsingItem(player);
		} else if (!blocking && wanted && !player.isUsingItem() && !player.isHandsBusy()) {
			raise(minecraft, player);
		}
	}

	private void raise(Minecraft minecraft, LocalPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);

			if (stack.has(DataComponents.BLOCKS_ATTACKS) && !player.getCooldowns().isOnCooldown(stack)) {
				minecraft.gameMode.useItem(player, hand);
				blocking = player.isUsingItem();
				return;
			}
		}
	}

	private boolean wantsToAttack(Minecraft minecraft, LocalPlayer player) {
		if (minecraft.options.keyAttack.isDown()) {
			return true;
		}

		return (killAura.isActive() || triggerBot.isActive()) && player.getAttackStrengthScale(0.5F) >= 1
				&& rules.find(player, player.entityInteractionRange(), TargetPriority.NEAREST).isPresent();
	}

	private boolean isInDanger(LocalPlayer player) {
		return rules.find(player, range.get(), TargetPriority.NEAREST).isPresent()
				|| projectiles.get() && !player.level().getEntitiesOfClass(Projectile.class,
						player.getBoundingBox().inflate(PROJECTILE_RANGE), projectile -> isIncoming(player, projectile)).isEmpty();
	}

	private static boolean isIncoming(LocalPlayer player, Projectile projectile) {
		Vec3 movement = projectile.position().subtract(projectile.xo, projectile.yo, projectile.zo);
		Vec3 towardsPlayer = player.getBoundingBox().getCenter().subtract(projectile.position());
		return projectile.getOwner() != player && movement.length() > SLOWEST
				&& movement.normalize().dot(towardsPlayer.normalize()) > HEADING_FOR_YOU;
	}

	@Override
	protected void onDeactivate() {
		blocking = false;
	}
}
