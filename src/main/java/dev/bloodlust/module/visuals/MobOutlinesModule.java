package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

/** Uses the game's own glow outline, which shows through walls, in one colour per group. */
public final class MobOutlinesModule extends Module {
	public static final int NONE = MobFilter.NONE;

	public final MobFilter filter = new MobFilter();
	public final BooleanSetting items = new BooleanSetting("items", "Dropped items", false);

	public MobOutlinesModule() {
		super("mob_outlines", "Mob Outlines", "Outlines through walls", Category.VISUALS, Icon.GHOST);
		alsoKnownAs("ESP", "PlayerESP", "MobESP", "ItemESP");
		add(filter.kinds);
		add(filter.range);
		add(items);
	}

	/** The outline colour for this entity, or {@link #NONE}. */
	public int colorOf(Entity entity) {
		if (!isActive()) {
			return NONE;
		}

		if (entity instanceof ItemEntity) {
			return items.get() && filter.isInRange(entity) ? Theme.TEXT : NONE;
		}

		return filter.colorOf(entity);
	}
}
