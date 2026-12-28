package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/** Puts a see-through cone on your head, and on your friends' if you like. Only you see it. {@link ChinaHatLayer} draws it. */
public final class ChinaHatModule extends Module {
	public final BooleanSetting friends = add(new BooleanSetting("friends", "On friends too", true));
	public final NumberSetting fill = add(new NumberSetting("fill", "Fill", 50, 10, 100, 5, "%"));

	public ChinaHatModule() {
		super("china_hat", "China Hat", "A cone for your head", Category.VISUALS, Icon.CONE);
	}

	/** Whether the player with this entity ID has the hat on. */
	boolean isWornBy(int entityId) {
		if (!isActive()) {
			return false;
		}

		Minecraft minecraft = Minecraft.getInstance();
		Entity wearer = minecraft.level.getEntity(entityId);
		return wearer != null && (wearer == minecraft.player || friends.get() && Bloodlust.people().isFriend(wearer));
	}
}
