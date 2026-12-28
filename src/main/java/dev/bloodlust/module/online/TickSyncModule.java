package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import net.minecraft.client.player.LocalPlayer;

/** On a slow server attacks charge more slowly than your game shows. This makes automatic attacks wait for the server. */
public final class TickSyncModule extends Module {
	private final ServerClock clock;
	private int sinceAttack;

	public TickSyncModule(ServerClock clock) {
		super("tick_sync", "Tick Sync", "Attacks at server speed", Category.ONLINE, Icon.HOURGLASS);
		alsoKnownAs("TickSynchroniser", "TickSynchronizer");
		this.clock = clock;
	}

	public void afterAttack() {
		sinceAttack = 0;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		sinceAttack++;
	}

	/** Whether the attack is not charged yet from the server's point of view. */
	public boolean holdsBack(LocalPlayer player) {
		double slowness = ServerClock.FULL_SPEED / Math.max(1, clock.ticksPerSecond());
		return isActive() && sinceAttack < player.getCurrentItemAttackStrengthDelay() * slowness;
	}
}
