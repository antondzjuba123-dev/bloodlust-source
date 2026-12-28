package dev.bloodlust.module.online;

import net.minecraft.client.player.LocalPlayer;

/** A chat line that goes out after a moment, followed by a break in which no other one is accepted. */
final class DelayedLine {
	static final int TICKS_PER_SECOND = 20;

	private final int breakTicks;
	private String text = "";
	private int untilSent;
	private int untilNext;

	DelayedLine(int breakSeconds) {
		this.breakTicks = breakSeconds * TICKS_PER_SECOND;
	}

	void send(String line, double seconds) {
		if (untilNext == 0 && !line.isBlank()) {
			text = line;
			untilSent = (int) Math.round(seconds * TICKS_PER_SECOND);
			untilNext = untilSent + breakTicks;
		}
	}

	void tick(LocalPlayer player) {
		if (!text.isEmpty() && untilSent-- <= 0) {
			ChatLine.send(player, text);
			text = "";
		}

		untilNext = Math.max(0, untilNext - 1);
	}

	void cancel() {
		text = "";
		untilNext = 0;
	}
}
