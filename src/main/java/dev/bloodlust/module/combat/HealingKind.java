package dev.bloodlust.module.combat;

import dev.bloodlust.setting.Labeled;
import java.util.stream.StreamSupport;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

/** What Auto Heal may use up. */
public enum HealingKind implements Labeled {
	POTIONS("Splash potions"),
	SOUP("Soup and stew"),
	GOLDEN_APPLES("Golden apples");

	private final String label;

	HealingKind(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}

	boolean matches(ItemStack stack) {
		return switch (this) {
			case POTIONS -> stack.is(Items.SPLASH_POTION) && StreamSupport.stream(stack
					.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects().spliterator(), false)
					.anyMatch(effect -> effect.is(MobEffects.INSTANT_HEALTH) || effect.is(MobEffects.REGENERATION));
			case SOUP -> stack.is(Items.MUSHROOM_STEW) || stack.is(Items.RABBIT_STEW) || stack.is(Items.BEETROOT_SOUP);
			case GOLDEN_APPLES -> stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE);
		};
	}
}
