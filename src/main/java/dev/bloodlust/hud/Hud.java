package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.FrameClock;
import dev.bloodlust.module.ModuleManager;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;

/** Everything Bloodlust draws over the game while you play, from back to front. */
public final class Hud {
	private static final int DOWN = 1;
	private static final int UP = -1;

	private final HudLayout layout;
	private final NameTagHud nameTags;
	private final WaypointHud waypoints;
	private final CrosshairHud crosshair;
	private final WatermarkHud watermark;
	private final InfoHud info;
	private final PlayerFinderHud playerFinder;
	private final RadarHud radar;
	/** Plain panels below the radar. */
	private final Map<HudPanel, FactSource> panels = new EnumMap<>(HudPanel.class);
	private final Map<HudPanel, FactCache> facts = new EnumMap<>(HudPanel.class);
	private final LagHud lag;
	private final ModuleList moduleList;
	private final EffectTimerHud effectTimers;
	private final GearHud gear;
	private final KeystrokesHud keystrokes;
	private final CompassHud compass;
	private final LowHealthHud lowHealth;
	private final SpeedometerHud speedometer;
	private final TargetHud target;
	private final Toasts toasts;
	private final FrameClock clock = new FrameClock();

	public Hud(ModuleManager modules, HudLayout layout, Toasts toasts) {
		this.layout = layout;
		this.nameTags = new NameTagHud(modules.nameTags);
		this.waypoints = new WaypointHud(modules.waypoints);
		this.crosshair = new CrosshairHud(modules.crosshair);
		this.watermark = new WatermarkHud(modules.watermark);
		this.info = new InfoHud(modules.infoHud);
		this.playerFinder = new PlayerFinderHud(modules.playerFinder);
		this.radar = new RadarHud(modules.radar);
		this.panels.put(HudPanel.SESSION_STATS, modules.sessionStats);
		this.panels.put(HudPanel.PERFORMANCE, modules.performance);
		this.panels.put(HudPanel.PROFILER, modules.profiler);
		this.panels.put(HudPanel.SERVER_INFO, modules.serverInfo);
		this.panels.put(HudPanel.PACKET_INSPECTOR, modules.packetInspector);
		this.panels.put(HudPanel.EVENT_LOG, modules.eventLog);
		this.panels.put(HudPanel.ENTITY_COUNTER, modules.entityCounter);
		this.panels.put(HudPanel.MOON_DAY, modules.moonDayCounter);
		this.panels.put(HudPanel.COMBO_COUNTER, modules.comboCounter);
		this.panels.put(HudPanel.REACH_DISPLAY, modules.reachDisplay);
		this.panels.put(HudPanel.ITEM_COUNTER, modules.itemCounter);
		this.panels.put(HudPanel.STOPWATCH, modules.stopwatch);
		this.panels.keySet().forEach(panel -> facts.put(panel, new FactCache()));
		this.lag = new LagHud(modules.lagDetector);
		this.moduleList = new ModuleList(modules);
		this.effectTimers = new EffectTimerHud(modules.effectTimers);
		this.gear = new GearHud(modules.gearHud);
		this.keystrokes = new KeystrokesHud(modules.keystrokes);
		this.compass = new CompassHud(modules.compassHud);
		this.lowHealth = new LowHealthHud(modules.lowHealthWarning);
		this.speedometer = new SpeedometerHud(modules.speedometer);
		this.target = new TargetHud(modules.autoTarget);
		this.toasts = toasts;
	}

	public void render(Minecraft minecraft, LocalPlayer player, GuiGraphics graphics, float partialTick) {
		float seconds = clock.next();
		graphics.nextStratum();
		Canvas canvas = new Canvas(minecraft, graphics);

		layout.startFrame();

		nameTags.render(canvas, player, partialTick);
		waypoints.render(canvas, player);
		lowHealth.render(canvas, player);
		crosshair.render(canvas, minecraft, player);
		place(canvas, HudPanel.COMPASS, () -> compass.render(canvas, player, partialTick));

		// The debug screen uses the same corners.
		if (!minecraft.getDebugOverlay().showDebugScreen()) {
			renderCorners(canvas, minecraft, player, partialTick, seconds);
		}

		effectTimers.render(canvas, minecraft, player);
		float taken = place(canvas, HudPanel.GEAR, 0, UP, below -> gear.render(canvas, player));
		taken = place(canvas, HudPanel.KEYSTROKES, taken, UP, below -> keystrokes.render(canvas, minecraft, below, seconds));
		place(canvas, HudPanel.TARGET, () -> target.render(canvas, player, seconds));
		place(canvas, HudPanel.LAG, () -> lag.render(canvas, seconds));
		boolean downwards = layout.isRaised(HudPanel.NOTIFICATIONS);
		place(canvas, HudPanel.NOTIFICATIONS, taken, UP, below -> {
			toasts.render(canvas, below, downwards, seconds);
			return below;
		});
	}

	private void renderCorners(Canvas canvas, Minecraft minecraft, LocalPlayer player, float partialTick, float seconds) {
		float bottom = place(canvas, HudPanel.WATERMARK, 0, DOWN, top -> watermark.render(canvas, minecraft));
		bottom = place(canvas, HudPanel.INFO, bottom, DOWN, top -> info.render(canvas, minecraft, player, top, seconds));
		bottom = place(canvas, HudPanel.PLAYER_FINDER, bottom, DOWN, top -> playerFinder.render(canvas, player, top, partialTick));
		bottom = place(canvas, HudPanel.RADAR, bottom, DOWN, top -> radar.render(canvas, player, top, partialTick));
		bottom = place(canvas, HudPanel.SPEEDOMETER, bottom, DOWN, top -> speedometer.render(canvas, top));

		for (Map.Entry<HudPanel, FactSource> entry : panels.entrySet()) {
			FactSource panel = entry.getValue();

			if (panel.isActive()) {
				bottom = place(canvas, entry.getKey(), bottom, DOWN,
						top -> FactPanel.draw(canvas, top, panel.name(), facts.get(entry.getKey()).get(panel::facts)));
			}
		}

		place(canvas, HudPanel.MODULES, () -> moduleList.render(canvas, player, seconds));
	}

	/**
	 * Draws a panel where the player put it. One that was moved does not depend on its neighbours any more, and leaves its
	 * usual place to them.
	 *
	 * @param taken how much room its neighbours take up
	 * @param direction where they push it
	 * @return how much is taken including this panel
	 */
	private float place(Canvas canvas, HudPanel panel, float taken, int direction, Drawer drawer) {
		boolean moved = layout.isMoved(panel);
		float before = moved ? 0 : taken;
		layout.begin(canvas, panel, direction * before);
		float after = drawer.draw(before);
		layout.end(canvas, panel);
		return moved ? taken : after;
	}

	/** For a panel without neighbours. */
	private void place(Canvas canvas, HudPanel panel, Runnable drawer) {
		place(canvas, panel, 0, DOWN, before -> {
			drawer.run();
			return before;
		});
	}

	@FunctionalInterface
	private interface Drawer {
		/** Returns how much room is taken after drawing. */
		float draw(float taken);
	}
}
