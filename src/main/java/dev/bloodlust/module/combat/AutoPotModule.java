package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.EnumSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Throws splash potions from the hotbar at your feet: healing when you are hurt, speed and strength before a fight. */
public final class AutoPotModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final float STRAIGHT_DOWN = 90;
	/** How close something dangerous has to be before buffs are worth a potion. */
	private static final double THREAT_RANGE = 12;

	public final MultiSetting<PotKind> kinds =
			add(new MultiSetting<>("kinds", "Throw", PotKind.class, EnumSet.allOf(PotKind.class)));
	public final NumberSetting health = add(new NumberSetting("health", "Heal when health is", 10, 1, 19, 1, " of 20"));
	public final BooleanSetting buffsNeedThreat =
			add(new BooleanSetting("buffs_need_threat", "Buff only when a threat is near", true));
	public final NumberSetting delay = add(new NumberSetting("delay", "Time between throws", 0.5, 0.1, 5, 0.1, " s"));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private int pause;

	public AutoPotModule() {
		super("auto_pot", "Auto Pot", "Throws healing and buff potions at your feet", Category.COMBAT, Icon.POTION);
		alsoKnownAs("PotionThrower", "AutoPotion");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (pause > 0) {
			pause--;
			return;
		}

		if (minecraft.screen != null || minecraft.gameMode == null || player.isUsingItem() || player.isHandsBusy()) {
			return;
		}

		PotKind kind = pick(player);
		int slot = kind == null ? NOT_FOUND : find(player, kind);

		if (slot != NOT_FOUND) {
			throwDown(player, slot);
		}
	}

	/** Healing comes first. A buff is only worth it if you do not have it yet. */
	private PotKind pick(LocalPlayer player) {
		if (kinds.isSelected(PotKind.HEALING) && player.getHealth() <= health.get()
				&& find(player, PotKind.HEALING) != NOT_FOUND) {
			return PotKind.HEALING;
		}

		if (buffsNeedThreat.get() && NearbyThreats.nearest(player, THREAT_RANGE).isEmpty()) {
			return null;
		}

		for (PotKind kind : new PotKind[] {PotKind.SPEED, PotKind.STRENGTH}) {
			if (kinds.isSelected(kind) && !player.hasEffect(kind.effect()) && find(player, kind) != NOT_FOUND) {
				return kind;
			}
		}

		return null;
	}

	private int find(LocalPlayer player, PotKind kind) {
		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);

			if (kind.matches(stack) && !player.getCooldowns().isOnCooldown(stack)) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	private void throwDown(LocalPlayer player, int slot) {
		float before = player.getXRot();
		hotbar.to(player, slot);
		// The throw tells the server which way you look, so the view only has to be down for this moment.
		player.setXRot(STRAIGHT_DOWN);
		Minecraft.getInstance().gameMode.useItem(player, InteractionHand.MAIN_HAND);
		player.setXRot(before);
		hotbar.back(player);
		pause = (int) Math.round(delay.get() * 20);
	}

	@Override
	protected void onDeactivate() {
		pause = 0;
		hotbar.forget();
	}
}
