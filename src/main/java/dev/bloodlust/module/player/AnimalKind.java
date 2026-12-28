package dev.bloodlust.module.player;

import dev.bloodlust.setting.Labeled;
import java.util.Set;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.jspecify.annotations.Nullable;

/** The groups of animals Auto Breed can feed. */
public enum AnimalKind implements Labeled {
	COWS("Cows", EntityType.COW, EntityType.MOOSHROOM),
	SHEEP("Sheep", EntityType.SHEEP),
	PIGS("Pigs", EntityType.PIG),
	CHICKENS("Chickens", EntityType.CHICKEN),
	RABBITS("Rabbits", EntityType.RABBIT),
	GOATS("Goats", EntityType.GOAT),
	OTHER("Others");

	private final String label;
	private final Set<EntityType<?>> types;

	AnimalKind(String label, EntityType<?>... types) {
		this.label = label;
		this.types = Set.of(types);
	}

	@Override
	public String label() {
		return label;
	}

	/** The group this animal belongs to, or null for pets and horses, which need taming before they breed. */
	static @Nullable AnimalKind of(Animal animal) {
		if (animal instanceof TamableAnimal || animal instanceof AbstractHorse) {
			return null;
		}

		for (AnimalKind kind : values()) {
			if (kind.types.contains(animal.getType())) {
				return kind;
			}
		}

		return OTHER;
	}
}
