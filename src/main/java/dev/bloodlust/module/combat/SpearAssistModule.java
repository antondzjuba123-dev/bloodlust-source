package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Aiming;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PiercingWeapon;

/**
 * Takes out a spear when a target is close and jabs at them, which also makes a spear with the Lunge enchantment
 * dash forward. Goes back to the earlier item once the target is gone.
 */
public final class SpearAssistModule extends Module {
	private static final int NOT_FOUND = -1;
	/** The spear is taken out this much earlier than it is used, because a new item has to charge first. */
	private static final double READY_MARGIN = 2;
	/** Close enough to the line of sight to hit, in degrees. */
	private static final double AIMED = 4;

	public final NumberSetting range = add(new NumberSetting("range", "Jab range", 4, 1.5, 6, 0.1, " blocks"));
	public final BooleanSetting switchBack = add(new BooleanSetting("switch_back", "Switch back afterwards", true));
	public final BooleanSetting sprintOnly = add(new BooleanSetting("sprint_only", "Only when sprinting", true));
	public final TargetRules rules = new TargetRules();

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private boolean switched;

	public SpearAssistModule() {
		super("spear_assist", "Spear Assist", "Takes out a spear and jabs at close targets", Category.COMBAT, Icon.LONG_JUMP);
		alsoKnownAs("LungeAssist", "SpearAura");
		add(rules.kinds);
		add(rules.needsSight);
		add(rules.spareNamed);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		Optional<LivingEntity> target = minecraft.screen != null || minecraft.gameMode == null || player.isUsingItem()
				|| player.isHandsBusy() || sprintOnly.get() && !player.isSprinting()
						? Optional.empty()
						: rules.find(player, range.get() + READY_MARGIN, TargetPriority.NEAREST);

		if (target.isEmpty()) {
			putAway(player);
			return;
		}

		if (!player.getMainHandItem().has(DataComponents.PIERCING_WEAPON)) {
			int slot = findSpear(player);

			if (slot == NOT_FOUND) {
				return;
			}

			hotbar.to(player, slot);
			switched = true;
		}

		jab(player, target.get());
	}

	private void jab(LocalPlayer player, LivingEntity target) {
		ItemStack spear = player.getMainHandItem();
		PiercingWeapon piercing = spear.get(DataComponents.PIERCING_WEAPON);

		if (piercing == null || TargetRules.distance(player, target) > range.get()
				|| player.getAttackStrengthScale(0.5F) < 1 || player.cannotAttackWithItem(spear, 0)) {
			return;
		}

		// The jab goes where you look, and the server only learns the new view with the next movement update.
		if (Aiming.angleTo(player, target) > AIMED) {
			Aiming.turn(player, target.getBoundingBox().getCenter().subtract(player.getEyePosition()), 1);
			return;
		}

		Minecraft.getInstance().gameMode.piercingAttack(piercing);
		player.swing(InteractionHand.MAIN_HAND);
	}

	private void putAway(LocalPlayer player) {
		if (switched) {
			switched = false;

			if (switchBack.get()) {
				hotbar.back(player);
			} else {
				hotbar.forget();
			}
		}
	}

	/** The spear that hits hardest. */
	private static int findSpear(LocalPlayer player) {
		int best = NOT_FOUND;
		double bestDamage = -1;

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);

			if (stack.has(DataComponents.PIERCING_WEAPON) && !ItemStats.isWornOut(stack)) {
				double damage = ItemStats.bonus(stack, Attributes.ATTACK_DAMAGE);

				if (damage > bestDamage) {
					best = slot;
					bestDamage = damage;
				}
			}
		}

		return best;
	}

	@Override
	protected void onDeactivate() {
		switched = false;
		hotbar.forget();
	}
}
