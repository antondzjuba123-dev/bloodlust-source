package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;

/** Fires a firework rocket from the hotbar or off hand when you glide and get slow. Needs rockets in the inventory bar. */
public final class AutoFireworkModule extends Module {
	private static final double TICKS_PER_SECOND = 20;
	private static final int NOT_FOUND = -1;
	/** Long enough ago that nothing is waiting. */
	private static final int LONG_AGO = Integer.MIN_VALUE / 2;

	public final NumberSetting speed = add(new NumberSetting("speed", "Fire when slower than", 15, 5, 40, 1, " blocks/s"));
	public final NumberSetting delay = add(new NumberSetting("delay", "Wait between rockets", 2, 0.5, 10, 0.5, " s"));
	public final BooleanSetting useHotbar = add(new BooleanSetting("use_hotbar", "Take rockets from the hotbar", true));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private int lastFired = LONG_AGO;

	public AutoFireworkModule() {
		super("auto_firework", "Auto Firework", "Fires rockets when you glide too slow", Category.MOVEMENT, Icon.ROCKET);
	}

	/**
	 * Fires one rocket if you are gliding, have one in reach and the wait is over. Other modules use this too, even when
	 * this one is off. Returns whether a rocket was fired.
	 */
	public boolean launch(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		int slot = find(player);

		if (!player.isFallFlying() || minecraft.gameMode == null || minecraft.screen != null || slot == NOT_FOUND
				|| player.tickCount - lastFired < delay.get() * TICKS_PER_SECOND) {
			return false;
		}

		boolean offHand = slot == Inventory.SLOT_OFFHAND;
		InteractionHand hand = offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

		if (!offHand) {
			hotbar.to(player, slot);
		}

		boolean fired = minecraft.gameMode.useItem(player, hand).consumesAction();
		hotbar.back(player);

		if (fired) {
			player.swing(hand);
			lastFired = player.tickCount;
		}

		return fired;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (player.isFallFlying() && player.getDeltaMovement().length() * TICKS_PER_SECOND < speed.get()) {
			launch(player);
		}
	}

	@Override
	protected void onDeactivate() {
		hotbar.forget();
	}

	@Override
	protected void onWorldLeft() {
		hotbar.forget();
		lastFired = LONG_AGO;
	}

	/** The off hand comes first, because using it needs no change of the selected slot. */
	private int find(LocalPlayer player) {
		Inventory inventory = player.getInventory();

		if (inventory.getItem(Inventory.SLOT_OFFHAND).is(Items.FIREWORK_ROCKET)) {
			return Inventory.SLOT_OFFHAND;
		}

		if (!useHotbar.get()) {
			return NOT_FOUND;
		}

		if (inventory.getSelectedItem().is(Items.FIREWORK_ROCKET)) {
			return inventory.getSelectedSlot();
		}

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			if (inventory.getItem(slot).is(Items.FIREWORK_ROCKET)) {
				return slot;
			}
		}

		return NOT_FOUND;
	}
}
