package dev.bloodlust.module.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.gui.render.FrameClock;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Zooms in while its key is held. The mouse slows down to match, and the wheel changes the zoom. */
public final class ZoomModule extends Module {
	private static final float WHEEL_STEP = 1.25F;
	private static final float MAX_ZOOM = 40;

	public final NumberSetting amount = add(new NumberSetting("amount", "Zoom", 4, 1.5, 10, 0.5, "x"));
	public final BooleanSetting smooth = add(new BooleanSetting("smooth", "Smooth", true));
	public final BooleanSetting wheel = add(new BooleanSetting("wheel", "Mouse wheel changes it", true));

	private final Smooth current = new Smooth(1, 16);
	private final FrameClock clock = new FrameClock();
	private float wheelFactor = 1;

	public ZoomModule() {
		super("zoom", "Zoom", "Hold to look closer", Category.VISUALS, Icon.ZOOM);
		setKey(InputConstants.KEY_C);
		setEnabled(true);
	}

	@Override
	public boolean usesHeldKey() {
		return true;
	}

	public boolean isZooming() {
		Minecraft minecraft = Minecraft.getInstance();
		return isActive() && key() != NO_KEY && minecraft.screen == null
				&& InputConstants.isKeyDown(minecraft.getWindow(), key());
	}

	/** Called whenever the game works out the field of view. */
	public float apply(float fieldOfView) {
		float goal = isZooming() ? Math.clamp(amount.get().floatValue() * wheelFactor, 1, MAX_ZOOM) : 1;

		if (!smooth.get()) {
			current.snap(goal);
		}

		return fieldOfView / current.update(goal, clock.next());
	}

	/** How much of a mouse movement should reach the camera. */
	public double turnScale() {
		return 1 / current.get();
	}

	/** Returns true if the wheel was used for zooming and should not change the hotbar slot. */
	public boolean scroll(double amountScrolled) {
		if (!wheel.get() || amountScrolled == 0 || !isZooming()) {
			return false;
		}

		float next = amountScrolled > 0 ? wheelFactor * WHEEL_STEP : wheelFactor / WHEEL_STEP;
		float base = amount.get().floatValue();
		wheelFactor = Math.clamp(next, 1 / base, MAX_ZOOM / base);
		return true;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (!isZooming()) {
			wheelFactor = 1;
		}
	}
}
