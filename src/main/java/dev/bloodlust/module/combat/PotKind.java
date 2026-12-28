package dev.bloodlust.module.combat;

import dev.bloodlust.setting.Labeled;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

/** What Auto Pot may throw. */
public enum PotKind implements Labeled {
	HEALING("Healing", MobEffects.INSTANT_HEALTH),
	SPEED("Speed", MobEffects.SPEED),
	STRENGTH("Strength", MobEffects.STRENGTH);

	private final String label;
	private final Holder<MobEffect> effect;

	PotKind(String label, Holder<MobEffect> effect) {
		this.label = label;
		this.effect = effect;
	}

	@Override
	public String label() {
		return label;
	}

	Holder<MobEffect> effect() {
		return effect;
	}

	/** Whether this is a splash potion that gives this effect. */
	boolean matches(ItemStack stack) {
		if (!stack.is(Items.SPLASH_POTION)) {
			return false;
		}

		for (MobEffectInstance instance : stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
				.getAllEffects()) {
			if (instance.is(effect)) {
				return true;
			}
		}

		return false;
	}
}
