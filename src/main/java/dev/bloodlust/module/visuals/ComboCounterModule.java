package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** A panel with how many hits you landed in a row without being hit yourself. */
public final class ComboCounterModule extends Module implements FactSource {
	private static final int TICKS_PER_SECOND = 20;
	/** How long after your attack the target still counts as hurt by you. Longer than most connections take. */
	private static final int TICKS_TO_LAND = 15;

	public final NumberSetting timeout = add(new NumberSetting("timeout", "Ends after", 3, 1, 10, 0.5, " s"));

	private @Nullable LivingEntity target;
	private int sinceAttack;
	private int sinceHit;
	private int targetHurt;
	private int ownHurt;
	private int combo;
	private int best;

	public ComboCounterModule() {
		super("combo_counter", "Combo Counter", "Counts your hits in a row", Category.VISUALS, Icon.COMBO);
		alsoKnownAs("ComboDisplay", "HitCounter");
	}

	public void afterAttack(Entity attacked) {
		if (isActive() && attacked instanceof LivingEntity living) {
			if (living != target) {
				target = living;
				targetHurt = living.hurtTime;
			}

			sinceAttack = 0;
		}
	}

	@Override
	protected void onTick(LocalPlayer player) {
		sinceAttack++;
		sinceHit++;

		// The time somebody stays red only ever goes up when a new hit has landed, so wasted swings don't count.
		if (target != null) {
			if (target.hurtTime > targetHurt && sinceAttack <= TICKS_TO_LAND) {
				combo++;
				best = Math.max(best, combo);
				sinceHit = 0;
			}

			targetHurt = target.hurtTime;
		}

		if (player.hurtTime > ownHurt || sinceHit > timeout.get() * TICKS_PER_SECOND) {
			combo = 0;
		}

		ownHurt = player.hurtTime;
	}

	@Override
	protected void onDeactivate() {
		target = null;
		combo = 0;
		best = 0;
		ownHurt = 0;
	}

	/** Hits in a row right now. */
	public int combo() {
		return combo;
	}

	@Override
	public List<Fact> facts() {
		return List.of(new Fact("Now", Integer.toString(combo)), new Fact("Best", Integer.toString(best)));
	}
}
