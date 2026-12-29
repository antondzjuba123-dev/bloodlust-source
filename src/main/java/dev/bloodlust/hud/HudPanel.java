package dev.bloodlust.hud;

/** The panels that can be moved to another place. */
public enum HudPanel {
	WATERMARK("Watermark"),
	INFO("Info HUD"),
	PLAYER_FINDER("Player Finder"),
	RADAR("Radar"),
	SESSION_STATS("Session Stats"),
	PERFORMANCE("Performance Monitor"),
	PROFILER("Module Profiler"),
	SERVER_INFO("Server Info"),
	PACKET_INSPECTOR("Packet Inspector"),
	EVENT_LOG("Event Log"),
	MODULES("List of modules"),
	GEAR("Gear HUD"),
	KEYSTROKES("Keystrokes"),
	TARGET("Target"),
	COMPASS("Compass"),
	ENTITY_COUNTER("Entity Counter"),
	SPEEDOMETER("Speedometer"),
	MOON_DAY("Moon and Day Counter"),
	COMBO_COUNTER("Combo Counter"),
	REACH_DISPLAY("Reach Display"),
	ITEM_COUNTER("Item Counter"),
	STOPWATCH("Stopwatch"),
	LAG("Lag warning"),
	NOTIFICATIONS("Notifications");

	private final String label;

	HudPanel(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}
}
