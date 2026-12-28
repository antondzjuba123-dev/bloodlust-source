package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.online.TickSyncModule;
import dev.bloodlust.module.visuals.FreecamModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

/** You aim, it clicks: attacks whatever valid target is under the crosshair once the attack is fully charged. */
public final class TriggerBotModule extends Module {
	public final TargetRules rules = new TargetRules();

	private final FreecamModule freecam;
	private final CriticalsModule criticals;
	private final HitSelectModule hitSelect;
	private final TickSyncModule tickSync;

	public TriggerBotModule(FreecamModule freecam, CriticalsModule criticals, HitSelectModule hitSelect,
			TickSyncModule tickSync) {
		super("trigger_bot", "Trigger Bot", "Attacks what you aim at", Category.COMBAT, Icon.CLICK);
		this.freecam = freecam;
		this.criticals = criticals;
		this.hitSelect = hitSelect;
		this.tickSync = tickSync;
		add(rules.kinds);
		add(rules.spareNamed);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.screen != null || minecraft.gameMode == null || freecam.isActive() || player.isUsingItem()
				|| player.isHandsBusy() || player.getAttackStrengthScale(0.5F) < 1.0F) {
			return;
		}

		// The game only reports an entity here if it is close enough to hit and nothing is in the way.
		if (minecraft.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target
				&& rules.accepts(player, target, player.entityInteractionRange()) && !hitSelect.holdsBack(target)
				&& !criticals.holdsBack(player) && !tickSync.holdsBack(player)) {
			minecraft.gameMode.attack(player, target);
			player.swing(InteractionHand.MAIN_HAND);
		}
	}
}
