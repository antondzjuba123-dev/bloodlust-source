package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.module.visuals.InfoHudModule;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

/** Facts about where you are, in the top left corner. */
final class InfoHud {
	private static final int TICKS_PER_SECOND = 20;
	private static final int TICKS_PER_DAY = 24000;
	private static final int TICKS_PER_HOUR = 1000;
	private static final int HOUR_AT_TICK_ZERO = 6;
	private static final int NETHER_SCALE = 8;

	private final InfoHudModule options;
	private final Smooth speed = new Smooth(0, 8);
	private final FactCache facts = new FactCache();

	InfoHud(InfoHudModule options) {
		this.options = options;
	}

	/** Returns where the panel ends, or {@code top} if it is not there. */
	float render(Canvas canvas, Minecraft minecraft, LocalPlayer player, float top, float seconds) {
		double perTick = Math.hypot(player.getX() - player.xo, player.getZ() - player.zo);
		speed.update((float) perTick * TICKS_PER_SECOND, seconds);

		return options.isActive() ? FactPanel.draw(canvas, top, "", facts.get(() -> facts(minecraft, player))) : top;
	}

	private List<Fact> facts(Minecraft minecraft, LocalPlayer player) {
		List<Fact> facts = new ArrayList<>();
		BlockPos pos = player.blockPosition();
		Level level = player.level();

		if (options.position.get()) {
			facts.add(new Fact("Position", pos.getX() + "  " + pos.getY() + "  " + pos.getZ()));
		}

		if (options.otherDimension.get()) {
			if (level.dimension() == Level.OVERWORLD) {
				facts.add(new Fact("Nether", Math.floorDiv(pos.getX(), NETHER_SCALE) + "  "
						+ Math.floorDiv(pos.getZ(), NETHER_SCALE)));
			} else if (level.dimension() == Level.NETHER) {
				facts.add(new Fact("Overworld", pos.getX() * NETHER_SCALE + "  " + pos.getZ() * NETHER_SCALE));
			}
		}

		if (options.direction.get()) {
			facts.add(new Fact("Facing", describe(player.getDirection())));
		}

		if (options.biome.get()) {
			level.getBiome(pos).unwrapKey().ifPresent(key -> facts.add(
					new Fact("Biome", Component.translatable(key.identifier().toLanguageKey("biome")).getString())));
		}

		if (options.speed.get()) {
			facts.add(new Fact("Speed", String.format(Locale.ROOT, "%.1f m/s", speed.get())));
		}

		if (options.time.get()) {
			facts.add(new Fact("Time", describeTime(level.getDayTime())));
		}

		if (options.fps.get()) {
			facts.add(new Fact("FPS", Integer.toString(minecraft.getFps())));
		}

		ClientPacketListener connection = minecraft.getConnection();

		// In your own world there is nothing to measure.
		if (options.ping.get() && connection != null && !minecraft.hasSingleplayerServer()) {
			PlayerInfo info = connection.getPlayerInfo(player.getUUID());

			if (info != null) {
				facts.add(new Fact("Ping", info.getLatency() + " ms"));
			}
		}

		return facts;
	}

	private static String describe(Direction direction) {
		String name = direction.getName();
		String sign = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? "+" : "-";
		return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1) + " (" + sign
				+ direction.getAxis().getName().toUpperCase(Locale.ROOT) + ")";
	}

	private static String describeTime(long ticks) {
		long ofDay = ticks % TICKS_PER_DAY;
		long hour = (ofDay / TICKS_PER_HOUR + HOUR_AT_TICK_ZERO) % 24;
		long minute = ofDay % TICKS_PER_HOUR * 60 / TICKS_PER_HOUR;
		return String.format(Locale.ROOT, "Day %d, %02d:%02d", ticks / TICKS_PER_DAY + 1, hour, minute);
	}
}
