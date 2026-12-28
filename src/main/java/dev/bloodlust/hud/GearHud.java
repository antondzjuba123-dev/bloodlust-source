package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.visuals.GearHudModule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Armour and held items with the uses they have left, in the bottom right corner. */
final class GearHud {
	private static final float MARGIN = 6;
	private static final float PADDING = 5;
	private static final float ITEM = 14;
	private static final float CELL_HEIGHT = 26;
	private static final float MIN_CELL_WIDTH = 22;
	/** Hotbar, off hand and attack indicator, in GUI pixels. The panel stays out of their way. */
	private static final float HOTBAR_WIDTH = 182 + 2 * 30;

	private static final List<EquipmentSlot> ARMOR =
			List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
	private static final List<EquipmentSlot> HANDS = List.of(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND);

	private final GearHudModule options;

	GearHud(GearHudModule options) {
		this.options = options;
	}

	/** Returns how much room the panel takes up above the bottom edge. */
	float render(Canvas canvas, LocalPlayer player) {
		List<ItemStack> gear = options.isActive() ? gear(player) : List.of();

		if (gear.isEmpty()) {
			return 0;
		}

		float cell = MIN_CELL_WIDTH;

		for (ItemStack stack : gear) {
			cell = Math.max(cell, canvas.textWidth(usesLeft(stack), TextStyle.SMALL_STRONG) + 5);
		}

		float room = (canvas.screenWidth() - canvas.fromGuiPixels(HOTBAR_WIDTH)) / 2 - MARGIN - 2 * PADDING;
		int perRow = Math.clamp((int) (room / cell), 1, gear.size());
		int rows = (gear.size() + perRow - 1) / perRow;
		float width = perRow * cell + 2 * PADDING;
		float height = rows * CELL_HEIGHT + 2 * PADDING - 2;

		canvas.begin(canvas.screenWidth() - MARGIN - width, canvas.screenHeight() - MARGIN - height);
		canvas.outlinedRoundRect(0, 0, width, height, 7, Theme.HUD, Theme.HUD_OUTLINE);

		for (int i = 0; i < gear.size(); i++) {
			ItemStack stack = gear.get(i);
			float centerX = PADDING + (i % perRow + 0.5F) * cell;
			float top = PADDING + i / perRow * CELL_HEIGHT;
			float share = (float) ItemStats.usesLeft(stack) / stack.getMaxDamage();
			canvas.item(stack, centerX - ITEM / 2, top, ITEM);
			canvas.textCentered(usesLeft(stack), centerX, top + ITEM + 5, TextStyle.SMALL_STRONG, Theme.condition(share));
		}

		canvas.end();
		return height + MARGIN;
	}

	private static String usesLeft(ItemStack stack) {
		return Integer.toString(ItemStats.usesLeft(stack));
	}

	private List<ItemStack> gear(LocalPlayer player) {
		List<ItemStack> gear = new ArrayList<>();

		if (options.armor.get()) {
			addWearing(gear, player, ARMOR);
		}

		if (options.hands.get()) {
			addWearing(gear, player, HANDS);
		}

		return gear;
	}

	private static void addWearing(List<ItemStack> gear, LocalPlayer player, List<EquipmentSlot> slots) {
		for (EquipmentSlot slot : slots) {
			if (player.getItemBySlot(slot).isDamageableItem()) {
				gear.add(player.getItemBySlot(slot));
			}
		}
	}
}
