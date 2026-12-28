package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Aiming;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Throws an ender pearl away from danger when your health gets low, then puts the view back where it was. */
public final class AutoPearlModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final int OFF_HAND = -2;
	/** Looking up this far makes a pearl fly far and not hit the ground right in front of you. */
	private static final float ESCAPE_PITCH = -30;
	private static final float BEHIND = 180;
	private static final int TICKS_BEFORE_RETRY = 10;

	public final NumberSetting health = add(new NumberSetting("health", "Throw when health is", 6, 1, 19, 1, " of 20"));
	public final BooleanSetting needsThreat = add(new BooleanSetting("needs_threat", "Only if a threat is near", true));
	public final NumberSetting threatRange = add(new NumberSetting("threat_range", "Threat distance", 8, 3, 16, 1, " blocks"));
	public final NumberSetting cooldown = add(new NumberSetting("cooldown", "Time between throws", 3, 1, 30, 0.5, " s"));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private int pause;

	public AutoPearlModule() {
		super("auto_pearl", "Auto Pearl", "Throws a pearl to escape when you are low", Category.COMBAT, Icon.LEAP);
		alsoKnownAs("PearlEscape");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (pause > 0) {
			pause--;
			return;
		}

		if (player.getHealth() > health.get() || minecraft.screen != null || minecraft.gameMode == null
				|| player.isHandsBusy()) {
			return;
		}

		LivingEntity threat = NearbyThreats.nearest(player, threatRange.get()).orElse(null);

		if (needsThreat.get() && threat == null) {
			return;
		}

		int slot = find(player);

		if (slot == NOT_FOUND) {
			return;
		}

		throwAway(player, slot, threat);
	}

	private void throwAway(LocalPlayer player, int slot, LivingEntity threat) {
		Minecraft minecraft = Minecraft.getInstance();
		boolean offHand = slot == OFF_HAND;
		float yaw = player.getYRot();
		float pitch = player.getXRot();

		if (!offHand) {
			hotbar.to(player, slot);
		}

		// The throw tells the server which way you look, so the view only has to point away for this moment.
		player.setYRot(escapeYaw(player, threat));
		player.setXRot(ESCAPE_PITCH);
		boolean thrown = minecraft.gameMode
				.useItem(player, offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND).consumesAction();
		player.setYRot(yaw);
		player.setXRot(pitch);

		if (!offHand) {
			hotbar.back(player);
		}

		pause = thrown ? (int) Math.round(cooldown.get() * 20) : TICKS_BEFORE_RETRY;
	}

	/** Straight away from the threat. Without one, away from whatever hurt you last, or behind you. */
	private float escapeYaw(LocalPlayer player, LivingEntity threat) {
		LivingEntity source = threat != null ? threat : player.getLastHurtByMob();

		if (source == null) {
			return player.getYRot() + BEHIND;
		}

		Vec3 away = player.position().subtract(source.position());
		return away.horizontalDistanceSqr() < 1.0E-4 ? player.getYRot() + BEHIND : Aiming.yawTo(away);
	}

	private int find(LocalPlayer player) {
		if (isReady(player, player.getMainHandItem())) {
			return player.getInventory().getSelectedSlot();
		}

		if (isReady(player, player.getOffhandItem())) {
			return OFF_HAND;
		}

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			if (isReady(player, player.getInventory().getItem(slot))) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	private static boolean isReady(LocalPlayer player, ItemStack stack) {
		return stack.is(Items.ENDER_PEARL) && !player.getCooldowns().isOnCooldown(stack);
	}

	@Override
	protected void onDeactivate() {
		pause = 0;
		hotbar.forget();
	}
}
