package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.TextSetting;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

/**
 * Keeps crafting one thing while a crafting table or your inventory is open, until the ingredients run out. It can only
 * make what is in your recipe book.
 */
public final class AutoCraftModule extends Module {
	private static final int MAX_NAME_LENGTH = 40;
	/** The server has to put the ingredients into the grid and work out the result. */
	private static final int TICKS_TO_ANSWER = 6;
	/** Going through the whole recipe book takes a while, so after finding nothing it waits before it looks again. */
	private static final int TICKS_AFTER_NOTHING = 10;

	public final TextSetting item = add(new TextSetting("item", "Craft", "", "For example: torch", MAX_NAME_LENGTH));
	public final BooleanSetting wholeStacks = add(new BooleanSetting("whole_stacks", "As many as possible", true));
	public final NumberSetting delay = add(new NumberSetting("delay", "Delay", 2, 1, 20, 1, " ticks"));

	private int pause;

	public AutoCraftModule() {
		super("auto_craft", "Auto Craft", "Crafts one thing for you", Category.PLAYER, Icon.WRENCH);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (pause > 0) {
			pause--;
			return;
		}

		if (item.isBlank() || minecraft.gameMode == null || !(minecraft.screen instanceof AbstractContainerScreen<?> screen)
				|| !(screen.getMenu() instanceof AbstractCraftingMenu menu) || player.containerMenu != menu
				|| !menu.getCarried().isEmpty()) {
			return;
		}

		String wanted = item.get().strip().toLowerCase(Locale.ROOT).replace(' ', '_');
		Slot result = menu.getResultSlot();

		if (isCalled(result.getItem(), wanted)) {
			minecraft.gameMode.handleInventoryMouseClick(menu.containerId, result.index, 0, ClickType.QUICK_MOVE, player);
			pause = delay.get().intValue();
			return;
		}

		findRecipe(player, menu, wanted).ifPresentOrElse(recipe -> {
			minecraft.gameMode.handlePlaceRecipe(menu.containerId, recipe.id(), wholeStacks.get());
			pause = TICKS_TO_ANSWER + delay.get().intValue();
		}, () -> pause = TICKS_AFTER_NOTHING);
	}

	private static Optional<RecipeDisplayEntry> findRecipe(LocalPlayer player, AbstractCraftingMenu menu, String wanted) {
		StackedItemContents ingredients = new StackedItemContents();
		player.getInventory().fillStackedContents(ingredients);
		menu.fillCraftSlotsStackedContents(ingredients);
		ContextMap context = SlotDisplayContext.fromLevel(player.level());
		int room = menu.getGridWidth() * menu.getGridHeight();

		return player.getRecipeBook().getCollections().stream().flatMap(group -> group.getRecipes().stream())
				.filter(recipe -> recipe.craftingRequirements().map(List::size).orElse(Integer.MAX_VALUE) <= room)
				.filter(recipe -> recipe.resultItems(context).stream().anyMatch(stack -> isCalled(stack, wanted)))
				.filter(recipe -> recipe.canCraft(ingredients)).findFirst();
	}

	private static boolean isCalled(ItemStack stack, String wanted) {
		return !stack.isEmpty() && (BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().equals(wanted)
				|| stack.getItemName().getString().toLowerCase(Locale.ROOT).replace(' ', '_').equals(wanted));
	}

	@Override
	protected void onDeactivate() {
		pause = 0;
	}
}
