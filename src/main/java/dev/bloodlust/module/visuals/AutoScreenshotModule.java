package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.KillTracker;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** Takes a screenshot for you when you die, beat somebody or pick up a diamond. */
public final class AutoScreenshotModule extends Module {
	private static final int TICKS_PER_SECOND = 20;
	/** A second trigger this soon after the first would only give the same picture. */
	private static final int PAUSE = 3 * TICKS_PER_SECOND;
	private static final int NOT_COUNTED = -1;

	public final BooleanSetting onDeath = add(new BooleanSetting("on_death", "When you die", true));
	public final BooleanSetting onKill = add(new BooleanSetting("on_kill", "When you beat somebody", true));
	public final BooleanSetting onDiamond = add(new BooleanSetting("on_diamond", "When you pick up a diamond", true));
	public final NumberSetting delay = add(new NumberSetting("delay", "Wait", 0.5, 0, 3, 0.5, " s"));

	private final KillTracker kills;
	private int diamonds = NOT_COUNTED;
	/** Ticks until the screenshot is taken, or zero if none is waiting. */
	private int waiting;
	private int pause;
	private @Nullable String reason;
	private boolean dead;

	public AutoScreenshotModule(KillTracker kills) {
		super("auto_screenshot", "Auto Screenshot", "Takes pictures of big moments", Category.VISUALS, Icon.FILM);
		alsoKnownAs("Screenshot", "KillScreenshot", "DeathScreenshot");
		this.kills = kills;
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		dead = false;
		diamonds = NOT_COUNTED;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (onKill.get() && !kills.justDied().isEmpty()) {
			schedule("You beat somebody");
		}

		int now = countDiamonds(player.getInventory());

		// Taking diamonds out of a chest is not finding them, and neither is shuffling them around.
		if (onDiamond.get() && diamonds != NOT_COUNTED && now > diamonds && Minecraft.getInstance().screen == null) {
			schedule("You picked up a diamond");
		}

		diamonds = now;
		countDown();
	}

	@Override
	protected void onIdleTick(LocalPlayer player) {
		if (!isEnabled()) {
			reset();
			return;
		}

		if (onDeath.get() && player.isDeadOrDying() && !dead) {
			dead = true;
			schedule("You died");
		}

		countDown();
	}

	private static int countDiamonds(Inventory inventory) {
		int count = 0;

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			count += stack.is(Items.DIAMOND) ? stack.getCount() : 0;
		}

		return count;
	}

	private void schedule(String why) {
		if (waiting == 0 && pause == 0) {
			waiting = Math.max(1, Math.round(delay.get().floatValue() * TICKS_PER_SECOND));
			reason = why;
		}
	}

	private void countDown() {
		pause = Math.max(0, pause - 1);

		if (waiting > 0 && --waiting == 0) {
			take();
		}
	}

	private void take() {
		Minecraft minecraft = Minecraft.getInstance();
		String why = reason == null ? "" : reason;
		pause = PAUSE;
		reason = null;
		// The game tells us where it saved the picture once it is written, which happens on another thread.
		Screenshot.grab(minecraft.gameDirectory, minecraft.getMainRenderTarget(),
				saved -> minecraft.execute(() -> Bloodlust.toasts().tell(Icon.FILM, "Screenshot taken", why)));
	}

	private void reset() {
		diamonds = NOT_COUNTED;
		waiting = 0;
		pause = 0;
		reason = null;
		dead = false;
	}

	@Override
	protected void onWorldLeft() {
		reset();
	}
}
