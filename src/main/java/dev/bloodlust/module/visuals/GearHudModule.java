package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Chooses what the gear panel shows, and warns in time. {@link dev.bloodlust.hud.GearHud} draws the panel. */
public final class GearHudModule extends Module {
	private static final double LOW = 0.1;

	public final BooleanSetting armor = add(new BooleanSetting("armor", "Armour", true));
	public final BooleanSetting hands = add(new BooleanSetting("hands", "Held items", true));
	public final BooleanSetting warn = add(new BooleanSetting("warn", "Warn before it breaks", true));

	/** Slots that were warned about already. A slot leaves the set when something better is in it. */
	private final Set<EquipmentSlot> warned = EnumSet.noneOf(EquipmentSlot.class);

	public GearHudModule() {
		super("gear_hud", "Gear HUD", "How worn your gear is", Category.VISUALS, Icon.SHIELD);
		alsoKnownAs("ArmorHUD");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			ItemStack stack = player.getItemBySlot(slot);

			if (!stack.isDamageableItem() || ItemStats.usesLeft(stack) > stack.getMaxDamage() * LOW) {
				warned.remove(slot);
			} else if (warn.get() && warned.add(slot)) {
				Bloodlust.toasts().warn(stack.getHoverName().getString(), ItemStats.usesLeft(stack) + " uses left");
			}
		}
	}

	@Override
	protected void onDeactivate() {
		warned.clear();
	}
}
