package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Feeds adult animals around you with food from your hotbar, so that they pair up and have young. The game does not
 * tell the client who is ready, so animals that were fed are left alone for the time they need to recover.
 */
public final class AutoBreedModule extends Module {
	private static final int NOT_FOUND = -1;
	private static final double MILLIS_PER_TICK = 50;
	/** Animals have young about five minutes apart. */
	private static final int TICKS_TO_RECOVER = 6000;
	/** How far away animals still count towards the limit, and as a partner. */
	private static final double HERD_RADIUS = 16;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 3, 1, 6, 1, " blocks"));
	public final NumberSetting delay = add(new NumberSetting("delay", "Wait between animals", 500, 50, 3000, 50, " ms"));
	public final MultiSetting<AnimalKind> kinds = add(new MultiSetting<>("kinds", "Animals", AnimalKind.class,
			EnumSet.of(AnimalKind.COWS, AnimalKind.SHEEP, AnimalKind.PIGS, AnimalKind.CHICKENS)));
	public final NumberSetting limit = add(new NumberSetting("limit", "Stop when this many are near", 10, 2, 40, 1, " animals"));
	public final BooleanSetting spareNamed = add(new BooleanSetting("spare_named", "Spare named animals", true));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	/** Animals that were fed, and the tick from which they may be fed again. */
	private final Map<UUID, Integer> fed = new HashMap<>();
	private int ticks;
	private int pause;

	public AutoBreedModule() {
		super("auto_breed", "Auto Breed", "Feeds animals so that they breed", Category.PLAYER, Icon.HEART);
		alsoKnownAs("AutoFeed", "AnimalFarm");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		ticks++;
		fed.values().removeIf(until -> ticks > until);

		if (pause > 0) {
			pause--;
			return;
		}

		if (minecraft.gameMode == null || minecraft.screen != null || player.isUsingItem() || kinds.get().isEmpty()) {
			return;
		}

		Animal animal = findHungry(player);

		if (animal == null) {
			return;
		}

		int slot = findFood(player.getInventory(), animal);

		if (slot == NOT_FOUND) {
			return;
		}

		hotbar.to(player, slot);

		if (minecraft.gameMode.interact(player, animal, InteractionHand.MAIN_HAND).consumesAction()) {
			player.swing(InteractionHand.MAIN_HAND);
			fed.put(animal.getUUID(), ticks + TICKS_TO_RECOVER);
		}

		hotbar.back(player);
		pause = Math.max(0, (int) Math.round(delay.get() / MILLIS_PER_TICK) - 1);
	}

	/** The closest adult within reach that can be fed, if it has a partner nearby and the herd is not too big yet. */
	private @Nullable Animal findHungry(LocalPlayer player) {
		List<Animal> herd = player.level().getEntitiesOfClass(Animal.class, player.getBoundingBox().inflate(HERD_RADIUS));
		double reach = range.get();
		Animal best = null;
		double bestDistance = Double.MAX_VALUE;

		for (Animal animal : herd) {
			double distance = player.distanceToSqr(animal);

			if (distance < bestDistance && distance <= reach * reach && isReady(animal)
					&& player.isWithinEntityInteractionRange(animal, 0) && hasRoomAndPartner(herd, animal)) {
				best = animal;
				bestDistance = distance;
			}
		}

		return best;
	}

	private boolean isReady(Animal animal) {
		AnimalKind kind = AnimalKind.of(animal);
		return kind != null && kinds.get().contains(kind) && animal.isAlive() && !animal.isBaby()
				&& !fed.containsKey(animal.getUUID()) && !(spareNamed.get() && animal.hasCustomName());
	}

	private boolean hasRoomAndPartner(List<Animal> herd, Animal animal) {
		int alike = 0;
		int partners = 0;

		for (Animal other : herd) {
			if (other.getType() == animal.getType()) {
				alike++;

				if (other != animal && isReady(other)) {
					partners++;
				}
			}
		}

		return alike < limit.get() && partners > 0;
	}

	private static int findFood(Inventory inventory, Animal animal) {
		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (!stack.isEmpty() && animal.isFood(stack)) {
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
		fed.clear();
		hotbar.forget();
		pause = 0;
	}
}
