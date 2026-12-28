package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;

/** Takes out a mace while you fall onto a target, and goes back to the earlier item afterwards. */
public final class MaceAssistModule extends Module {
	private static final int NOT_FOUND = -1;

	public final NumberSetting minimumFall = add(new NumberSetting("minimum_fall", "Fall at least", 3, 1.5, 30, 0.5, " blocks"));
	public final NumberSetting range = add(new NumberSetting("range", "Target range", 5, 2, 12, 0.5, " blocks"));
	public final BooleanSetting switchBack = add(new BooleanSetting("switch_back", "Switch back afterwards", true));
	public final TargetRules rules = new TargetRules();

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private boolean switched;

	public MaceAssistModule() {
		super("mace_assist", "Mace Assist", "Takes out your mace as you fall onto a target", Category.COMBAT, Icon.HAMMER);
		alsoKnownAs("MaceSwap", "SmashAssist");
		add(rules.kinds);
		add(rules.needsSight);
		add(rules.spareNamed);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (isFallingOnTarget(player)) {
			takeOut(player);
		} else if (switched) {
			switched = false;

			if (switchBack.get()) {
				hotbar.back(player);
			} else {
				hotbar.forget();
			}
		}
	}

	private boolean isFallingOnTarget(LocalPlayer player) {
		return Minecraft.getInstance().screen == null && !player.onGround() && !player.isInWater()
				&& !player.getAbilities().flying && player.fallDistance >= minimumFall.get()
				&& rules.find(player, range.get(), TargetPriority.NEAREST).isPresent();
	}

	private void takeOut(LocalPlayer player) {
		if (switched || player.isUsingItem() || player.getMainHandItem().is(Items.MACE)) {
			return;
		}

		int slot = findMace(player);

		if (slot != NOT_FOUND) {
			hotbar.to(player, slot);
			switched = true;
		}
	}

	private static int findMace(LocalPlayer player) {
		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			if (player.getInventory().getItem(slot).is(Items.MACE)) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	@Override
	protected void onDeactivate() {
		switched = false;
		hotbar.forget();
	}
}
