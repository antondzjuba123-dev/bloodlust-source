package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.EnumSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Uses something that heals from the hotbar when your health gets low, then goes back to the item you held. */
public final class AutoHealModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final float STRAIGHT_DOWN = 90;

	public final NumberSetting health = add(new NumberSetting("health", "Heal when health is", 10, 1, 19, 1, " of 20"));
	public final MultiSetting<HealingKind> kinds =
			add(new MultiSetting<>("kinds", "Use", HealingKind.class, EnumSet.allOf(HealingKind.class)));
	public final NumberSetting delay = add(new NumberSetting("delay", "Time between uses", 1, 0.2, 5, 0.2, " s"));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private boolean eating;
	private boolean switched;
	private int pause;

	public AutoHealModule() {
		super("auto_heal", "Auto Heal", "Heals you when you get hurt", Category.COMBAT, Icon.TEST_TUBE);
		alsoKnownAs("AutoSoup", "AutoPot");
	}

	/** While this is true the game must not stop eating just because the use button is up. */
	public boolean isEating() {
		return eating && isActive();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (eating && player.isUsingItem()) {
			return;
		}

		eating = false;

		if (switched) {
			switched = false;
			hotbar.back(player);
		}

		if (pause > 0) {
			pause--;
		} else if (player.getHealth() <= health.get()) {
			heal(player);
		}
	}

	private void heal(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		int slot = find(player);

		if (slot == NOT_FOUND || minecraft.gameMode == null || minecraft.screen != null || player.isUsingItem()
				|| player.isHandsBusy()) {
			return;
		}

		hotbar.to(player, slot);
		switched = true;
		pause = (int) Math.round(delay.get() * 20);

		if (HealingKind.POTIONS.matches(player.getMainHandItem())) {
			// The throw tells the server which way you look, so the view only has to be down for this moment.
			float before = player.getXRot();
			player.setXRot(STRAIGHT_DOWN);
			minecraft.gameMode.useItem(player, InteractionHand.MAIN_HAND);
			player.setXRot(before);
		} else {
			minecraft.gameMode.useItem(player, InteractionHand.MAIN_HAND);
			eating = player.isUsingItem();
		}
	}

	private int find(LocalPlayer player) {
		for (HealingKind kind : kinds.options()) {
			for (int slot = 0; kinds.isSelected(kind) && slot < Inventory.getSelectionSize(); slot++) {
				ItemStack stack = player.getInventory().getItem(slot);

				if (kind.matches(stack) && !player.getCooldowns().isOnCooldown(stack)) {
					return slot;
				}
			}
		}

		return NOT_FOUND;
	}

	@Override
	protected void onDeactivate() {
		eating = false;
		switched = false;
		pause = 0;
		hotbar.forget();
	}
}
