package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.online.TickSyncModule;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

/** Attacks a target in reach every time the attack cooldown is full. */
public final class KillAuraModule extends Module {
	// The integrated server refuses hits from further than 6 blocks in survival, so the slider stops there.
	public final NumberSetting range = add(new NumberSetting("range", "Attack range", 4, 1, 6, 0.1, " blocks"));
	public final ModeSetting<TargetPriority> priority =
			add(new ModeSetting<>("priority", "Attack first", TargetPriority.NEAREST));
	public final NumberSetting targets = add(new NumberSetting("count", "Targets at once", 1, 1, 6, 1, ""));
	public final TargetRules rules = new TargetRules();
	public final BooleanSetting followAutoTarget =
			new BooleanSetting("follow_auto_target", "Follow Auto Target", true);

	private final AutoTargetModule autoTarget;
	private final ShieldBreakerModule weapons;
	private final CriticalsModule criticals;
	private final HitSelectModule hitSelect;
	private final TickSyncModule tickSync;

	public KillAuraModule(AutoTargetModule autoTarget, ShieldBreakerModule weapons, CriticalsModule criticals,
			HitSelectModule hitSelect, TickSyncModule tickSync) {
		super("kill_aura", "Kill Aura", "Attacks targets in reach", Category.COMBAT, Icon.SWORD);
		this.autoTarget = autoTarget;
		this.weapons = weapons;
		this.criticals = criticals;
		this.hitSelect = hitSelect;
		this.tickSync = tickSync;
		alsoKnownAs("MultiAura");
		add(rules.kinds);
		add(followAutoTarget);
		add(rules.needsSight);
		add(rules.spareNamed);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.screen != null || minecraft.gameMode == null || player.isUsingItem() || player.isHandsBusy()) {
			return;
		}

		pickTarget(player).ifPresent(target -> {
			// Changing weapons starts the charge again, so do it as soon as there is a target.
			if (weapons.prepare(player, target) || player.getAttackStrengthScale(0.5F) < 1.0F || hitSelect.holdsBack(target)
					|| criticals.holdsBack(player) || tickSync.holdsBack(player)) {
				return;
			}

			List<LivingEntity> others = findOthers(player, target);
			minecraft.gameMode.attack(player, target);
			others.forEach(other -> minecraft.gameMode.attack(player, other));
			player.swing(InteractionHand.MAIN_HAND);
		});
	}

	/** The first hit uses up the charge, so everybody after the first target takes much less damage. */
	private List<LivingEntity> findOthers(LocalPlayer player, LivingEntity target) {
		int count = targets.get().intValue() - 1;

		if (count == 0) {
			return List.of();
		}

		return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range.get() + 1),
				entity -> entity != target && rules.accepts(player, entity, range.get())).stream()
				.sorted(priority.get().order(player)).limit(count).toList();
	}

	private Optional<LivingEntity> pickTarget(LocalPlayer player) {
		LivingEntity followed = followAutoTarget.get() ? autoTarget.target() : null;

		// Auto Target looks further than the aura can hit, so its choice still has to pass this module's own rules.
		if (followed != null && rules.accepts(player, followed, range.get())) {
			return Optional.of(followed);
		}

		return rules.find(player, range.get(), priority.get());
	}
}
