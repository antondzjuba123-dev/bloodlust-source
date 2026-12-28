package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Holds back hits that would be wasted: on somebody who was hurt a moment ago, or on thin air. */
public final class HitSelectModule extends Module {
	public final BooleanSetting hurt = add(new BooleanSetting("hurt", "Wait while they are still hurt", true));
	public final BooleanSetting clicks = add(new BooleanSetting("clicks", "Your own clicks too", true));
	public final BooleanSetting misses = add(new BooleanSetting("misses", "Don't swing at nothing", true));

	public HitSelectModule() {
		super("hit_select", "Hit Select", "Saves hits for when they count", Category.COMBAT, Icon.TIMER);
		alsoKnownAs("NoMiss");
		misses.showWhen(clicks::get);
	}

	/** After being hurt, a creature can't be hurt again for half a second. */
	boolean holdsBack(Entity target) {
		return isActive() && hurt.get() && target instanceof LivingEntity living && living.hurtTime > 0;
	}

	/** Whether a click on what is under the crosshair should do nothing. */
	public boolean ignoresClick() {
		HitResult hit = Minecraft.getInstance().hitResult;

		if (!isActive() || !clicks.get() || hit == null) {
			return false;
		}

		return hit instanceof EntityHitResult entity ? holdsBack(entity.getEntity())
				: misses.get() && hit.getType() == HitResult.Type.MISS;
	}
}
