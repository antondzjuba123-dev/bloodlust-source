package dev.bloodlust.hud;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.util.Util;

/** Remembers the rows of a panel for a moment, as putting them together again for every single frame is a waste. */
final class FactCache {
	/** In milliseconds. Nothing in the game changes more often than this. */
	private static final long LIFETIME = 50;

	private List<Fact> facts = List.of();
	private long expires;

	List<Fact> get(Supplier<List<Fact>> source) {
		long now = Util.getMillis();

		if (now >= expires) {
			facts = source.get();
			expires = now + LIFETIME;
		}

		return facts;
	}
}
