package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.MultiSetting;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.Nullable;

/**
 * Limits the mouse wheel and the number keys to the hotbar slots you pick. The wheel skips the others, and their
 * number keys do nothing.
 */
public final class HotbarCycleModule extends Module {
	/** The game's input code has no access to the module manager, so the latest module of this kind answers it. */
	private static @Nullable HotbarCycleModule current;

	public final MultiSetting<HotbarSlot> slots = add(new MultiSetting<>("slots", "Slots", HotbarSlot.class,
			EnumSet.of(HotbarSlot.ONE, HotbarSlot.TWO, HotbarSlot.THREE)));

	public HotbarCycleModule() {
		super("hotbar_cycle", "Hotbar Cycle", "Scrolls only through the slots you pick", Category.PLAYER, Icon.KEYBOARD);
		alsoKnownAs("SlotLock", "HotbarLimit");
		current = this;
	}

	/** Called by the mouse wheel. {@code vanilla} is the slot the game picked, {@code step} is -1 or 1 along the hotbar. */
	public static int scroll(int vanilla, int step) {
		HotbarCycleModule module = current;
		return module == null || !module.isUsable() ? vanilla : module.skipForward(vanilla, step);
	}

	/** Called by the number keys. Returns false if the key must not change the slot. */
	public static boolean allowsKey(int slot) {
		HotbarCycleModule module = current;
		return module == null || !module.isUsable() || module.isPicked(slot);
	}

	/** Without any slot picked there would be nowhere to go, so the game keeps its own behaviour. */
	private boolean isUsable() {
		return isActive() && !slots.get().isEmpty();
	}

	private boolean isPicked(int slot) {
		return slots.get().contains(HotbarSlot.values()[slot]);
	}

	private int skipForward(int from, int step) {
		Set<HotbarSlot> picked = slots.get();
		int size = Inventory.getSelectionSize();
		int slot = from;

		for (int i = 0; i < size && !picked.contains(HotbarSlot.values()[slot]); i++) {
			slot = Math.floorMod(slot + step, size);
		}

		return slot;
	}
}
