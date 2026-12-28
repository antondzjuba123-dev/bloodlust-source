package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.FrameClock;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Picks how wide your view is while you walk, sprint, fly or use an item. Zoom still works on top of it. */
public final class FovChangerModule extends Module {
	private static final float CHANGE_SPEED = 10;

	public final NumberSetting walking = add(new NumberSetting("walking", "Walking", 80, 30, 130, 1, "\u00B0"));
	public final NumberSetting sprinting = add(new NumberSetting("sprinting", "Sprinting", 90, 30, 130, 1, "\u00B0"));
	public final NumberSetting flying = add(new NumberSetting("flying", "Flying", 90, 30, 130, 1, "\u00B0"));
	public final NumberSetting usingItems = add(new NumberSetting("using_items", "Using an item", 70, 30, 130, 1, "\u00B0"));
	public final BooleanSetting smooth = add(new BooleanSetting("smooth", "Smooth", true));

	private final ZoomModule zoom;
	private final Smooth current = new Smooth(0, CHANGE_SPEED);
	private final FrameClock clock = new FrameClock();
	private float goal;
	private boolean started;

	public FovChangerModule(ZoomModule zoom) {
		super("fov_changer", "FOV Changer", "Different view width for walking and more", Category.VISUALS, Icon.VIDEO);
		alsoKnownAs("FOV", "FieldOfView", "DynamicFOV");
		this.zoom = zoom;
	}

	/** Called whenever the game works out the field of view. The game's own sprint widening still comes on top. */
	public float apply(float fieldOfView) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;

		if (!isActive() || player == null) {
			return fieldOfView;
		}

		// While the zoom key is held the view stays as it was, so that the two do not fight over it.
		if (!started || !zoom.isZooming()) {
			goal = wantedBy(player);
		}

		if (!started || !smooth.get()) {
			current.snap(goal);
			started = true;
		}

		float base = minecraft.options.fov().get().floatValue();
		return fieldOfView * current.update(goal, clock.next()) / base;
	}

	private float wantedBy(LocalPlayer player) {
		NumberSetting setting;

		if (player.isUsingItem()) {
			setting = usingItems;
		} else if (player.getAbilities().flying || player.isFallFlying()) {
			setting = flying;
		} else if (player.isSprinting()) {
			setting = sprinting;
		} else {
			setting = walking;
		}

		return setting.get().floatValue();
	}

	@Override
	protected void onDeactivate() {
		started = false;
	}

	@Override
	protected void onWorldLeft() {
		started = false;
	}
}
