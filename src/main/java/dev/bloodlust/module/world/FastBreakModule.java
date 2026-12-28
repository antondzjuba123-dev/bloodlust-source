package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.SharedValue;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/** Multiplies mining speed. The integrated server times every block itself, so it uses the same number. */
public final class FastBreakModule extends Module {
	public final NumberSetting multiplier = add(new NumberSetting("multiplier", "Mining speed", 3, 1, 10, 0.5, "x"));
	public final BooleanSetting noPause = add(new BooleanSetting("no_pause", "No pause between blocks", true));

	private final SharedValue factor = new SharedValue();

	public FastBreakModule() {
		super("fast_break", "Fast Break", "Mine blocks faster", Category.WORLD, Icon.HAMMER);
		alsoKnownAs("SpeedMine");
	}

	/** Safe to call from any thread. */
	public float apply(Player player, float speed) {
		return speed * (float) factor.get(player, 1);
	}

	/** The game waits 5 ticks after each block. In creative that wait is what keeps one click from clearing a row. */
	public int pauseAfterBlock(LocalPlayer player, int normal) {
		return isActive() && noPause.get() && !player.hasInfiniteMaterials() ? 0 : normal;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		factor.set(player, multiplier.get());
	}

	@Override
	protected void onDeactivate() {
		factor.clear();
	}
}
