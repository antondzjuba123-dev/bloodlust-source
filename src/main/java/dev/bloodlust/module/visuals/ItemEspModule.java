package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/** Outlines items lying on the ground, through walls. Valuable ones glow in gold. */
public final class ItemEspModule extends Module {
	public static final int NONE = MobFilter.NONE;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 32, 8, 128, 8, " blocks"));
	public final BooleanSetting onlyValuable = add(new BooleanSetting("only_valuable", "Only valuable items", false));

	/** Whether an item is valuable no matter how it was made. The server's own thread asks too, so this is shared. */
	private final Map<Item, Boolean> valuable = new ConcurrentHashMap<>();

	public ItemEspModule() {
		super("item_esp", "Item ESP", "Shows dropped items through walls", Category.VISUALS, Icon.GEM);
		alsoKnownAs("ItemOutlines", "LootESP", "DroppedItems");
	}

	/** The outline colour for this entity, or {@link #NONE}. */
	public int colorOf(Entity entity) {
		LocalPlayer player = Minecraft.getInstance().player;

		// In your own world, the server has a copy of every item and can ask from its own thread.
		if (!isActive() || player == null || !(entity instanceof ItemEntity item) || item.level() != player.level()
				|| !item.isAlive() || item.distanceToSqr(player) > range.get() * range.get()) {
			return NONE;
		}

		boolean worthIt = isValuable(item.getItem());
		return worthIt ? Theme.WARNING : onlyValuable.get() ? NONE : Theme.TEXT;
	}

	private boolean isValuable(ItemStack stack) {
		return stack.isEnchanted() || stack.has(DataComponents.STORED_ENCHANTMENTS)
				|| valuable.computeIfAbsent(stack.getItem(), ItemEspModule::isValuableKind);
	}

	private static boolean isValuableKind(Item item) {
		String name = BuiltInRegistries.ITEM.getKey(item).getPath();
		return name.contains("diamond") || name.contains("netherite") || name.equals("totem_of_undying")
				|| item instanceof BlockItem block && block.getBlock() instanceof ShulkerBoxBlock;
	}

	@Override
	protected void onWorldLeft() {
		valuable.clear();
	}
}
