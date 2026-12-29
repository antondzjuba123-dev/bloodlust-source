package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.MultiSetting;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** A panel with how many of the important items you carry, off hand included. */
public final class ItemCounterModule extends Module implements FactSource {
	public final MultiSetting<CountedItem> items = add(new MultiSetting<>("items", "Count", CountedItem.class,
			EnumSet.of(CountedItem.TOTEMS, CountedItem.GOLDEN_APPLES, CountedItem.ARROWS, CountedItem.PEARLS)));
	public final BooleanSetting held = add(new BooleanSetting("held", "What you hold", true));
	public final BooleanSetting hideEmpty = add(new BooleanSetting("hide_empty", "Leave out what you have none of", false));

	public ItemCounterModule() {
		super("item_counter", "Item Counter", "Counts what you carry", Category.VISUALS, Icon.PACKAGE);
		alsoKnownAs("ArrowCounter", "TotemCounter", "ItemHUD");
	}

	@Override
	public List<Fact> facts() {
		LocalPlayer player = Minecraft.getInstance().player;

		if (player == null) {
			return List.of();
		}

		List<Fact> facts = new ArrayList<>();
		ItemStack inHand = player.getMainHandItem();

		if (held.get() && !inHand.isEmpty()) {
			int count = count(player, stack -> stack.is(inHand.getItem()));
			facts.add(new Fact(inHand.getHoverName().getString(), Integer.toString(count)));
		}

		for (CountedItem item : items.get()) {
			int count = count(player, item::matches);

			if (count > 0 || !hideEmpty.get()) {
				facts.add(new Fact(item.label(), Integer.toString(count)));
			}
		}

		return facts;
	}

	private static int count(LocalPlayer player, Predicate<ItemStack> wanted) {
		Inventory inventory = player.getInventory();
		int count = 0;

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			count += wanted.test(stack) ? stack.getCount() : 0;
		}

		return count;
	}
}
