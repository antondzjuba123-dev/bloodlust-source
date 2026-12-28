package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;

/** Eats the best food from the hotbar or off hand when you get hungry, then goes back to the item you held. */
public final class AutoEatModule extends Module {
	private static final int NOTHING = -1;
	/** Below this the game stops you from sprinting, so eating is more important than mining. */
	private static final int STARVING = 6;
	private static final int TICKS_BETWEEN_TRIES = 20;

	public final NumberSetting hunger = add(new NumberSetting("hunger", "Eat when food drops to", 14, 1, 19, 1, " of 20"));
	public final BooleanSetting saveGolden = add(new BooleanSetting("save_golden", "Save golden apples", true));
	public final BooleanSetting skipRisky = add(new BooleanSetting("skip_risky", "Skip risky food", true));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private boolean eating;
	private int pause;

	public AutoEatModule() {
		super("auto_eat", "Auto Eat", "Eats when you get hungry", Category.PLAYER, Icon.UTENSILS);
	}

	/** While this is true the game must not stop eating just because the use button is up. */
	public boolean isEating() {
		return eating && isActive();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (eating) {
			if (!player.isUsingItem()) {
				eating = false;
				hotbar.back(player);
			}

			return;
		}

		if (pause > 0) {
			pause--;
		} else if (wantsFood(player)) {
			startEating(player);
		}
	}

	private boolean wantsFood(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		int food = player.getFoodData().getFoodLevel();

		if (food > hunger.get() || minecraft.screen != null || player.isUsingItem() || player.isHandsBusy()) {
			return false;
		}

		return food <= STARVING || !minecraft.options.keyAttack.isDown();
	}

	private void startEating(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		int slot = findFood(player);

		if (slot == NOTHING || minecraft.gameMode == null) {
			return;
		}

		boolean offHand = slot == Inventory.SLOT_OFFHAND;

		if (!offHand) {
			hotbar.to(player, slot);
		}

		minecraft.gameMode.useItem(player, offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
		eating = player.isUsingItem();

		if (!eating) {
			hotbar.back(player);
			pause = TICKS_BETWEEN_TRIES;
		}
	}

	private int findFood(LocalPlayer player) {
		Inventory inventory = player.getInventory();
		int best = NOTHING;
		double bestValue = 0;

		for (int i = 0; i <= Inventory.getSelectionSize(); i++) {
			int slot = i == Inventory.getSelectionSize() ? Inventory.SLOT_OFFHAND : i;
			ItemStack stack = inventory.getItem(slot);
			FoodProperties food = stack.get(DataComponents.FOOD);

			if (food == null || !isAllowed(stack) || player.getCooldowns().isOnCooldown(stack)) {
				continue;
			}

			double value = food.nutrition() + food.saturation();

			if (value > bestValue) {
				best = slot;
				bestValue = value;
			}
		}

		return best;
	}

	private boolean isAllowed(ItemStack stack) {
		Consumable consumable = stack.get(DataComponents.CONSUMABLE);

		if (consumable == null || saveGolden.get()
				&& (stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE))) {
			return false;
		}

		return !skipRisky.get() || !stack.has(DataComponents.SUSPICIOUS_STEW_EFFECTS)
				&& consumable.onConsumeEffects().stream().noneMatch(AutoEatModule::isRisky);
	}

	/** Food poisoning, poison and the chorus fruit's teleport. */
	private static boolean isRisky(ConsumeEffect effect) {
		return effect instanceof TeleportRandomlyConsumeEffect
				|| effect instanceof ApplyStatusEffectsConsumeEffect status && status.effects().stream()
						.anyMatch(it -> it.getEffect().value().getCategory() == MobEffectCategory.HARMFUL);
	}

	@Override
	protected void onDeactivate() {
		eating = false;
		pause = 0;
		hotbar.forget();
	}
}
