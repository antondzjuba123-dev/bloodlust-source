package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Warns once, with a sound, when a tool in your hand or a piece of armour you wear is almost broken. */
public final class DurabilityAlertModule extends Module {
	private static final List<EquipmentSlot> ARMOR =
			List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
	private static final List<EquipmentSlot> HANDS = List.of(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND);
	private static final float PERCENT = 100;

	public final NumberSetting threshold = add(new NumberSetting("threshold", "Warn below", 10, 1, 50, 1, "%"));
	public final BooleanSetting armor = add(new BooleanSetting("armor", "Armour", true));
	public final BooleanSetting hands = add(new BooleanSetting("hands", "Held items", true));
	public final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", true));
	public final BooleanSetting toast = add(new BooleanSetting("toast", "Message on screen", true));

	/** The item in each slot that was warned about already. A slot is let go of when something better is in it. */
	private final Map<EquipmentSlot, Item> warned = new EnumMap<>(EquipmentSlot.class);

	public DurabilityAlertModule() {
		super("durability_alert", "Durability Alert", "Warns before tools and armour break", Category.VISUALS, Icon.ANVIL);
		alsoKnownAs("BreakWarning", "ArmorWarning", "ToolWarning");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		boolean alert = false;

		if (armor.get()) {
			alert = check(player, ARMOR);
		} else {
			warned.keySet().removeAll(ARMOR);
		}

		if (hands.get()) {
			alert |= check(player, HANDS);
		} else {
			warned.keySet().removeAll(HANDS);
		}

		if (alert && sound.get()) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ANVIL_LAND, 1.4F, 0.6F));
		}
	}

	/** Returns whether something new is about to break. */
	private boolean check(LocalPlayer player, List<EquipmentSlot> slots) {
		boolean alert = false;

		for (EquipmentSlot slot : slots) {
			ItemStack stack = player.getItemBySlot(slot);

			if (!isAlmostBroken(stack)) {
				warned.remove(slot);
			} else if (warned.put(slot, stack.getItem()) != stack.getItem()) {
				alert = true;

				if (toast.get()) {
					int left = Math.round(ItemStats.usesLeft(stack) * PERCENT / stack.getMaxDamage());
					Bloodlust.toasts().warn(stack.getHoverName().getString(),
							"Almost broken: " + ItemStats.usesLeft(stack) + " uses left (" + left + "%)");
				}
			}
		}

		return alert;
	}

	private boolean isAlmostBroken(ItemStack stack) {
		return stack.isDamageableItem() && ItemStats.usesLeft(stack) <= stack.getMaxDamage() * threshold.get() / PERCENT;
	}

	@Override
	protected void onDeactivate() {
		warned.clear();
	}

	@Override
	protected void onWorldLeft() {
		warned.clear();
	}
}
