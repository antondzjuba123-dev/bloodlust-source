package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Makes creatures easier to hit by letting the crosshair miss them by a little. */
public final class HitBoxesModule extends Module {
	public final NumberSetting extra = add(new NumberSetting("extra", "Extra size", 0.2, 0.1, 1, 0.1, " blocks"));
	public final TargetRules rules = new TargetRules();

	public HitBoxesModule() {
		super("hit_boxes", "Hit Boxes", "Bigger targets to aim at", Category.COMBAT, Icon.HITBOX);
		add(rules.kinds);
	}

	/** How far from this entity the crosshair may be. The integrated server asks too, and gets the normal answer. */
	public float apply(Entity entity, float radius) {
		return entity instanceof LivingEntity living && entity.level().isClientSide() && isActive()
				&& entity != Minecraft.getInstance().player && TargetKind.of(living).stream().anyMatch(rules.kinds::isSelected)
						? Math.max(radius, extra.get().floatValue())
						: radius;
	}
}
