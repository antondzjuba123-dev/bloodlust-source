package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;

/** Remembers how fast you went. {@link dev.bloodlust.hud.SpeedometerHud} draws the graph. */
public final class SpeedometerModule extends Module {
	private static final int TICKS_PER_SECOND = 20;
	private static final int LONGEST = 60;
	/** Nobody moves this far in one tick, so it was a teleport. */
	private static final double TELEPORT = 10;

	public final NumberSetting length = add(new NumberSetting("length", "Time shown", 15, 5, LONGEST, 5, " s"));
	public final ModeSetting<SpeedUnit> unit = add(new ModeSetting<>("unit", "Unit", SpeedUnit.BLOCKS_PER_SECOND));

	/** Blocks per second in each of the latest ticks. The oldest one is overwritten first. */
	private final float[] speeds = new float[LONGEST * TICKS_PER_SECOND];
	private int measured;

	public SpeedometerModule() {
		super("speedometer", "Speedometer", "Graph of how fast you go", Category.VISUALS, Icon.ACTIVITY);
		alsoKnownAs("SpeedGraph", "SpeedDisplay", "BPS");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		double moved = Math.hypot(player.getX() - player.xo, player.getZ() - player.zo);
		speeds[measured++ % speeds.length] = moved < TELEPORT ? (float) moved * TICKS_PER_SECOND : 0;
	}

	/** How many ticks the graph covers. */
	public int window() {
		return Math.min(length.get().intValue() * TICKS_PER_SECOND, speeds.length);
	}

	/** The speed in blocks per second, {@code ago} ticks ago. Zero before there was anything to measure. */
	public float speedAgo(int ago) {
		return ago < measured && ago < speeds.length ? speeds[Math.floorMod(measured - 1 - ago, speeds.length)] : 0;
	}

	@Override
	protected void onDeactivate() {
		measured = 0;
	}

	@Override
	protected void onWorldLeft() {
		measured = 0;
	}
}
