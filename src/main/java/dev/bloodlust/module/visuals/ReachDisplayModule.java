package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

/** A panel with how far away you were when you hit somebody. Only shows it, {@code Reach} is what changes it. */
public final class ReachDisplayModule extends Module implements FactSource {
	private double last;
	private double longest;
	private double total;
	private int hits;

	public ReachDisplayModule() {
		super("reach_display", "Reach Display", "Distance of your last hit", Category.VISUALS, Icon.RULER);
		alsoKnownAs("HitDistance", "RangeDisplay");
	}

	public void afterAttack(LocalPlayer player, Entity target) {
		if (isActive()) {
			// From the eyes to the nearest point of the target, which is how the game measures it too.
			last = Math.sqrt(target.getBoundingBox().distanceToSqr(player.getEyePosition()));
			longest = Math.max(longest, last);
			total += last;
			hits++;
		}
	}

	@Override
	protected void onDeactivate() {
		last = 0;
		longest = 0;
		total = 0;
		hits = 0;
	}

	/** Distance of the last hit in blocks, or 0 before the first one. */
	public double last() {
		return last;
	}

	@Override
	public List<Fact> facts() {
		if (hits == 0) {
			return List.of(new Fact("Last hit", "None yet"));
		}

		return List.of(new Fact("Last hit", blocks(last)), new Fact("Average", blocks(total / hits)),
				new Fact("Longest", blocks(longest)));
	}

	private static String blocks(double distance) {
		return String.format(Locale.ROOT, "%.2f blocks", distance);
	}
}
