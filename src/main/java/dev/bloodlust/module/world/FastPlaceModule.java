package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.BlockItem;

/** Shortens the wait between two blocks while the use button is held. */
public final class FastPlaceModule extends Module {
	private static final double MILLIS_PER_TICK = 50;

	public final NumberSetting delay = add(new NumberSetting("delay", "Wait between blocks", 50, 50, 150, 50, " ms"));
	public final BooleanSetting blocksOnly = add(new BooleanSetting("blocks_only", "Only with blocks in hand", true));

	public FastPlaceModule() {
		super("fast_place", "Fast Place", "Place blocks faster", Category.WORLD, Icon.LAYERS);
		alsoKnownAs("FastUse");
	}

	/** Ticks to wait after using an item. The game's own value is 4, which is 200 ms. */
	public int ticksBetweenUses(LocalPlayer player, int normal) {
		boolean applies = isActive() && (!blocksOnly.get() || player.getMainHandItem().getItem() instanceof BlockItem
				|| player.getOffhandItem().getItem() instanceof BlockItem);
		return applies ? (int) Math.round(delay.get() / MILLIS_PER_TICK) : normal;
	}
}
