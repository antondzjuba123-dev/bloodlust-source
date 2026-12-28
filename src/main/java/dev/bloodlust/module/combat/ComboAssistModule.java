package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;

/** Lets go of the forward key for a moment after every hit. The next one then pushes the target away again. */
public final class ComboAssistModule extends Module {
	public final NumberSetting pause = add(new NumberSetting("pause", "Let go for", 2, 1, 6, 1, " ticks"));

	private int left;

	public ComboAssistModule() {
		super("combo_assist", "Combo Assist", "Keeps knocking them back", Category.COMBAT, Icon.COMBO);
		alsoKnownAs("W-Tap");
	}

	public void beforeAttack(LocalPlayer player, Entity target) {
		if (isActive() && target instanceof LivingEntity && player.isSprinting()) {
			left = pause.get().intValue();
		}
	}

	/** Takes the forward and sprint keys away while the pause lasts. */
	public Input apply(Input keys) {
		return left > 0 && isActive()
				? new Input(false, keys.backward(), keys.left(), keys.right(), keys.jump(), keys.shift(), false)
				: keys;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		left = Math.max(0, left - 1);
	}

	@Override
	protected void onDeactivate() {
		left = 0;
	}
}
