package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.SharedValue;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/** Lengthens your arms. The integrated server checks distances too, so it uses the same numbers. */
public final class ReachModule extends Module {
	public final NumberSetting blocks = add(new NumberSetting("blocks", "Block reach", 7, 4.5, 12, 0.5, " blocks"));
	public final NumberSetting mobs = add(new NumberSetting("mobs", "Mob reach", 4.5, 3, 8, 0.5, " blocks"));

	private final SharedValue blockRange = new SharedValue();
	private final SharedValue mobRange = new SharedValue();

	public ReachModule() {
		super("reach", "Reach", "Reach further than normal", Category.PLAYER, Icon.RULER);
	}

	/** Safe to call from any thread. Never shortens the normal reach. */
	public double blockRange(Player player, double normal) {
		return Math.max(normal, blockRange.get(player, normal));
	}

	/** Safe to call from any thread. Never shortens the normal reach. */
	public double mobRange(Player player, double normal) {
		return Math.max(normal, mobRange.get(player, normal));
	}

	@Override
	protected void onTick(LocalPlayer player) {
		blockRange.set(player, blocks.get());
		mobRange.set(player, mobs.get());
	}

	@Override
	protected void onDeactivate() {
		blockRange.clear();
		mobRange.clear();
	}
}
