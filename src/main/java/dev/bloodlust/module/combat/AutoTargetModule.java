package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** Keeps track of the nearest valid target, outlines it and feeds it to Kill Aura. */
public final class AutoTargetModule extends Module {
	public final NumberSetting range = add(new NumberSetting("range", "Detection range", 16, 4, 48, 1, " blocks"));
	public final ModeSetting<TargetPriority> priority =
			add(new ModeSetting<>("priority", "Pick first", TargetPriority.NEAREST));
	public final TargetRules rules = new TargetRules();
	public final BooleanSetting outline = new BooleanSetting("outline", "Outline target", true);
	public final BooleanSetting panel = new BooleanSetting("panel", "Show target panel", true);

	private @Nullable LivingEntity target;

	public AutoTargetModule() {
		super("auto_target", "Auto Target", "Marks the nearest target", Category.COMBAT, Icon.TARGET);
		alsoKnownAs("SmartTarget", "TargetESP", "TargetHUD");
		add(rules.kinds);
		add(outline);
		add(panel);
		add(rules.needsSight);
		add(rules.spareNamed);
	}

	/** The current target, or null if there is none or the module is not running. */
	public @Nullable LivingEntity target() {
		return isActive() ? target : null;
	}

	public boolean isOutlined(Entity entity) {
		return entity == target && outline.get() && isActive();
	}

	@Override
	protected void onTick(LocalPlayer player) {
		target = rules.find(player, range.get(), priority.get()).orElse(null);
	}

	@Override
	protected void onDeactivate() {
		target = null;
	}
}
