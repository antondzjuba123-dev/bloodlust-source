package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.SharedValue;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/** Makes you hungry more slowly. The server keeps count of that, so this works in your own worlds only. */
public final class AntiHungerModule extends Module {
	public final NumberSetting share = add(new NumberSetting("share", "Hunger that is left", 0, 0, 90, 10, "%"));

	private final SharedValue factor = new SharedValue();

	public AntiHungerModule() {
		super("anti_hunger", "Anti Hunger", "Stay full longer, own worlds", Category.PLAYER, Icon.DRUMSTICK);
	}

	/** Safe to call from any thread. */
	public float apply(Player player, float exhaustion) {
		return (float) (exhaustion * factor.get(player, 1));
	}

	@Override
	protected void onTick(LocalPlayer player) {
		factor.set(player, share.get() / 100);
	}

	@Override
	protected void onDeactivate() {
		factor.clear();
	}
}
