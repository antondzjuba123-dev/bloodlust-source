package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** Shears the sheep around you that have wool, using shears from your hotbar. */
public final class AutoShearModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final double MILLIS_PER_TICK = 50;
	/** The server needs a moment to tell us that the wool is gone. Until then the same sheep is left alone. */
	private static final int TICKS_BEFORE_RETRY = 20;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 3, 1, 6, 1, " blocks"));
	public final NumberSetting delay = add(new NumberSetting("delay", "Wait between sheep", 250, 50, 2000, 50, " ms"));
	public final BooleanSetting spareNamed = add(new BooleanSetting("spare_named", "Spare named sheep", true));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	/** Sheep that were just sheared, by entity id, and the tick from which they may be tried again. */
	private final Map<Integer, Integer> resting = new HashMap<>();
	private int ticks;
	private int pause;

	public AutoShearModule() {
		super("auto_shear", "Auto Shear", "Shears sheep that are ready", Category.PLAYER, Icon.FEATHER);
		alsoKnownAs("WoolFarm");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		ticks++;
		resting.values().removeIf(until -> ticks > until);

		if (pause > 0) {
			pause--;
			return;
		}

		if (minecraft.gameMode == null || minecraft.screen != null || player.isUsingItem()) {
			return;
		}

		int shears = findShears(player.getInventory());
		Sheep sheep = shears == NOT_FOUND ? null : findSheep(player);

		if (sheep == null) {
			return;
		}

		hotbar.to(player, shears);

		if (minecraft.gameMode.interact(player, sheep, InteractionHand.MAIN_HAND).consumesAction()) {
			player.swing(InteractionHand.MAIN_HAND);
		}

		hotbar.back(player);
		resting.put(sheep.getId(), ticks + TICKS_BEFORE_RETRY);
		pause = Math.max(0, (int) Math.round(delay.get() / MILLIS_PER_TICK) - 1);
	}

	private @Nullable Sheep findSheep(LocalPlayer player) {
		double reach = range.get();
		Sheep best = null;
		double bestDistance = Double.MAX_VALUE;

		for (Sheep sheep : player.level().getEntitiesOfClass(Sheep.class, player.getBoundingBox().inflate(reach))) {
			double distance = player.distanceToSqr(sheep);

			if (distance < bestDistance && isWorthShearing(sheep) && distance <= reach * reach
					&& player.isWithinEntityInteractionRange(sheep, 0)) {
				best = sheep;
				bestDistance = distance;
			}
		}

		return best;
	}

	private boolean isWorthShearing(Entity entity) {
		return entity instanceof Sheep sheep && sheep.readyForShearing() && !resting.containsKey(sheep.getId())
				&& !(spareNamed.get() && sheep.hasCustomName());
	}

	private static int findShears(Inventory inventory) {
		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			if (inventory.getItem(slot).is(Items.SHEARS)) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	@Override
	protected void onDeactivate() {
		reset();
	}

	@Override
	protected void onWorldLeft() {
		reset();
	}

	private void reset() {
		resting.clear();
		hotbar.forget();
		pause = 0;
	}
}
