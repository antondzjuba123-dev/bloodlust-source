package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.ModeSetting;
import net.minecraft.world.entity.player.PlayerSkin;

/** Gives you a cape that only you can see. Elytra take its colours too. */
public final class CapeModule extends Module {
	public final ModeSetting<CapeDesign> design = add(new ModeSetting<>("design", "Design", CapeDesign.DUSK));

	public CapeModule() {
		super("cape", "Cape", "A cape only you can see", Category.VISUALS, Icon.SHIRT);
	}

	public PlayerSkin apply(PlayerSkin skin) {
		return isActive() ? new PlayerSkin(skin.body(), design.get().texture, null, skin.model(), skin.secure()) : skin;
	}
}
