package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Weapon;

/** Takes out an axe when the target hides behind a shield, because axes knock shields out for a while. */
public final class ShieldBreakerModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final int TICKS_BEFORE_SWITCHING_BACK = 4;

	private final AutoWeaponModule autoWeapon;
	private final HotbarSwitch hotbar = new HotbarSwitch();
	private int sinceUsed;

	public ShieldBreakerModule(AutoWeaponModule autoWeapon) {
		super("shield_breaker", "Shield Breaker", "Takes an axe to shields", Category.COMBAT, Icon.SHIELD_OFF);
		this.autoWeapon = autoWeapon;
	}

	/** Takes out the right weapon for this target. Returns true if that changed the held item. */
	public boolean prepare(LocalPlayer player, Entity target) {
		int axe = isActive() && target instanceof LivingEntity living && living.isBlocking() ? findAxe(player) : NOT_FOUND;

		if (axe == NOT_FOUND) {
			return autoWeapon.prepare(player);
		}

		sinceUsed = 0;

		if (axe == player.getInventory().getSelectedSlot()) {
			return false;
		}

		hotbar.to(player, axe);
		return true;
	}

	private static int findAxe(LocalPlayer player) {
		Inventory inventory = player.getInventory();

		if (disablesShields(player.getMainHandItem())) {
			return inventory.getSelectedSlot();
		}

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			if (disablesShields(inventory.getItem(slot))) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	private static boolean disablesShields(ItemStack stack) {
		Weapon weapon = stack.get(DataComponents.WEAPON);
		return weapon != null && weapon.disableBlockingForSeconds() > 0 && !ItemStats.isWornOut(stack);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (++sinceUsed == TICKS_BEFORE_SWITCHING_BACK) {
			hotbar.back(player);
		}
	}

	@Override
	protected void onDeactivate() {
		hotbar.forget();
	}
}
