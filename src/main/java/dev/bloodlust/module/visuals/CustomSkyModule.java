package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.ModeSetting;
import net.minecraft.client.renderer.state.SkyRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector4f;

/** Paints the Overworld's sky and horizon in other colours. */
public final class CustomSkyModule extends Module {
	private static final float STARS = 0.8F;

	public final ModeSetting<SkyPaint> paint = add(new ModeSetting<>("paint", "Colours", SkyPaint.VIOLET));
	public final BooleanSetting stars = add(new BooleanSetting("stars", "Stars by day too", false));

	public CustomSkyModule() {
		super("custom_sky", "Custom Sky", "Other colours for the sky", Category.VISUALS, Icon.RAINBOW);
	}

	public void paint(SkyRenderState state) {
		if (isActive() && state.skybox == DimensionType.Skybox.OVERWORLD) {
			state.skyColor = paint.get().sky();
			state.starBrightness = stars.get() ? Math.max(state.starBrightness, STARS) : state.starBrightness;
		}
	}

	/** The distance fades into this colour, so it has to fit the sky. */
	public Vector4f paintHorizon(Vector4f color, DimensionType dimension) {
		if (!isActive() || dimension.skybox() != DimensionType.Skybox.OVERWORLD) {
			return color;
		}

		int horizon = paint.get().horizon();
		return new Vector4f(ARGB.redFloat(horizon), ARGB.greenFloat(horizon), ARGB.blueFloat(horizon), color.w);
	}
}
