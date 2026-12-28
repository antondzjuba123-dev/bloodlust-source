package dev.bloodlust.module.movement;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.mixin.RecipeBookComponentAccessor;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.entity.player.Input;
import org.jspecify.annotations.Nullable;

/**
 * Keeps the movement keys working in the inventory, chests and the like. Sneak is left out because Shift-clicking
 * needs that key, and everything stops while a text box is in use.
 */
public final class InventoryMoveModule extends Module {
	public InventoryMoveModule() {
		super("inventory_move", "Inventory Move", "Walk with inventory open", Category.MOVEMENT, Icon.BACKPACK);
	}

	/** The game lets go of every key when a screen opens, so this looks at the keyboard itself. */
	public Input apply(Input keys) {
		Minecraft minecraft = Minecraft.getInstance();

		if (!isActive() || !(minecraft.screen instanceof AbstractContainerScreen<?> screen) || isTyping(screen)) {
			return keys;
		}

		Options options = minecraft.options;
		return new Input(isHeld(minecraft, options.keyUp), isHeld(minecraft, options.keyDown),
				isHeld(minecraft, options.keyLeft), isHeld(minecraft, options.keyRight),
				isHeld(minecraft, options.keyJump), false, isHeld(minecraft, options.keySprint));
	}

	private static boolean isHeld(Minecraft minecraft, KeyMapping mapping) {
		InputConstants.Key key = InputConstants.getKey(mapping.saveString());
		return key.getType() == InputConstants.Type.KEYSYM && !mapping.isUnbound()
				&& InputConstants.isKeyDown(minecraft.getWindow(), key.getValue());
	}

	private static boolean isTyping(Screen screen) {
		for (GuiEventListener child : screen.children()) {
			EditBox box = child instanceof RecipeBookComponent<?> recipes
					? ((RecipeBookComponentAccessor) recipes).bloodlust$searchBox()
					: child instanceof EditBox direct ? direct : null;

			if (acceptsText(box)) {
				return true;
			}
		}

		return false;
	}

	private static boolean acceptsText(@Nullable EditBox box) {
		return box != null && box.isVisible() && box.canConsumeInput();
	}
}
