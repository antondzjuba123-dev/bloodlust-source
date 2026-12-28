package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Throws bottles of enchanting at your feet when your armour with Mending is worn down, until it is repaired. */
public final class AutoXpModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final float STRAIGHT_DOWN = 90;
	private static final double REPAIRED = 0.97;
	private static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
			EquipmentSlot.FEET, EquipmentSlot.OFFHAND);

	public final NumberSetting start = add(new NumberSetting("start", "Start when worn down to", 40, 5, 95, 5, "%"));
	public final NumberSetting delay = add(new NumberSetting("delay", "Delay", 3, 1, 20, 1, " ticks"));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private boolean repairing;
	private int pause;

	public AutoXpModule() {
		super("auto_xp", "Auto XP", "Repairs with XP bottles", Category.PLAYER, Icon.EXPERIENCE);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		double condition = worstCondition(player);
		boolean wasRepairing = repairing;
		repairing = condition <= (repairing ? REPAIRED : start.get() / 100);

		if (!repairing) {
			if (wasRepairing) {
				hotbar.back(player);
			}

			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		int slot = findBottles(player);

		if (pause-- > 0 || slot == NOT_FOUND || minecraft.gameMode == null || minecraft.screen != null || player.isUsingItem()) {
			return;
		}

		pause = delay.get().intValue() - 1;

		if (slot != player.getInventory().getSelectedSlot()) {
			hotbar.to(player, slot);
		}

		float before = player.getXRot();
		player.setXRot(STRAIGHT_DOWN);
		minecraft.gameMode.useItem(player, InteractionHand.MAIN_HAND);
		player.setXRot(before);
	}

	/** Share of uses left on the most worn piece that experience can repair. 1 if nothing needs it. */
	private static double worstCondition(LocalPlayer player) {
		return SLOTS.stream().map(player::getItemBySlot)
				.filter(stack -> stack.isDamaged() && AutoMendModule.hasMending(player, stack))
				.mapToDouble(AutoXpModule::condition).min().orElse(1);
	}

	private static double condition(ItemStack stack) {
		return 1 - (double) stack.getDamageValue() / stack.getMaxDamage();
	}

	private static int findBottles(LocalPlayer player) {
		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			if (player.getInventory().getItem(slot).is(Items.EXPERIENCE_BOTTLE)) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	@Override
	protected void onDeactivate() {
		repairing = false;
		pause = 0;
		hotbar.forget();
	}
}
