package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.FrameClock;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Aiming;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.visuals.FreecamModule;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** Pulls the view towards a target near the crosshair. You can still look wherever you want. */
public final class AimAssistModule extends Module {
	private static final double AIM_HEIGHT = 0.65;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 5, 2, 12, 0.5, " blocks"));
	public final NumberSetting cone = add(new NumberSetting("cone", "Aim within", 60, 10, 180, 10, "\u00B0 of your view"));
	public final NumberSetting strength = add(new NumberSetting("strength", "Strength", 4, 1, 15, 1, ""));
	public final BooleanSetting clicking = add(new BooleanSetting("clicking", "Only while attacking", false));
	public final TargetRules rules = new TargetRules();

	private final FreecamModule freecam;
	private final FrameClock clock = new FrameClock();
	private @Nullable LivingEntity target;

	public AimAssistModule(FreecamModule freecam) {
		super("aim_assist", "Aim Assist", "Helps you keep your aim", Category.COMBAT, Icon.AIM);
		this.freecam = freecam;
		add(rules.kinds);
		add(rules.needsSight);
		add(rules.spareNamed);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		boolean waits = minecraft.screen != null || freecam.isActive() || clicking.get() && !minecraft.options.keyAttack.isDown();
		target = waits ? null : rules.find(player, range.get(), TargetPriority.CROSSHAIR)
				.filter(entity -> Aiming.angleTo(player, entity) <= cone.get() / 2).orElse(null);
	}

	/** Every frame, because turning once per tick would look jerky. */
	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		float seconds = clock.next();

		if (target != null && target.isAlive()) {
			float share = 1 - (float) Math.exp(-strength.get() * seconds);
			Aiming.turn(player, target.getPosition(partialTick).add(0, target.getBbHeight() * AIM_HEIGHT, 0)
					.subtract(player.getEyePosition(partialTick)), share);
		}
	}

	@Override
	protected void onDeactivate() {
		target = null;
	}
}
