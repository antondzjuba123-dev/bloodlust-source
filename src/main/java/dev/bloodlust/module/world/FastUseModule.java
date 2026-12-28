package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.Labeled;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** Shortens the wait between two uses of bottles, snowballs, pearls and similar items while the use button is held. */
public final class FastUseModule extends Module {
	private static final double MILLIS_PER_TICK = 50;
	private static @Nullable FastUseModule instance;

	public final NumberSetting delay = add(new NumberSetting("delay", "Wait between uses", 50, 50, 150, 50, " ms"));
	public final MultiSetting<Kind> items = add(new MultiSetting<>("items", "Items", Kind.class,
			EnumSet.of(Kind.THROWN, Kind.POTIONS, Kind.EXPERIENCE, Kind.BOTTLES)));

	public FastUseModule() {
		super("fast_use", "Fast Use", "Use bottles and throwables faster", Category.WORLD, Icon.HAND);
		alsoKnownAs("FastThrow", "FastXP", "FastExp");
		instance = this;
	}

	/**
	 * Ticks to wait after using an item. Called by the game's own wait, from {@code FastUseMixin}. Blocks are left to
	 * Fast Place, and this never makes the wait longer than the value it is given.
	 */
	public static int ticksBetweenUses(LocalPlayer player, int normal) {
		FastUseModule module = instance;
		return module != null && module.isActive() && module.appliesTo(player)
				? Math.min(normal, (int) Math.round(module.delay.get() / MILLIS_PER_TICK))
				: normal;
	}

	private boolean appliesTo(LocalPlayer player) {
		Set<Kind> kinds = items.get();

		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);

			if (kinds.stream().anyMatch(kind -> kind.matches(stack))) {
				return true;
			}
		}

		return false;
	}

	/** The groups of items Fast Use can speed up. */
	public enum Kind implements Labeled {
		THROWN("Snowballs, eggs and pearls", Items.SNOWBALL, Items.EGG, Items.BLUE_EGG, Items.BROWN_EGG,
				Items.ENDER_PEARL, Items.WIND_CHARGE),
		POTIONS("Thrown potions", Items.SPLASH_POTION, Items.LINGERING_POTION),
		EXPERIENCE("Experience bottles", Items.EXPERIENCE_BOTTLE),
		BOTTLES("Glass bottles", Items.GLASS_BOTTLE),
		FIREWORKS("Firework rockets", Items.FIREWORK_ROCKET);

		private final String label;
		private final Set<Item> members;

		Kind(String label, Item... members) {
			this.label = label;
			this.members = Set.of(members);
		}

		@Override
		public String label() {
			return label;
		}

		boolean matches(ItemStack stack) {
			return members.contains(stack.getItem());
		}
	}
}
