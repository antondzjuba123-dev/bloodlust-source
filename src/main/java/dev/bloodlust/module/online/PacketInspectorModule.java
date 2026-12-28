package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;

/** A panel with the kinds of packets that go back and forth the most, counted over the last second. */
public final class PacketInspectorModule extends Module implements FactSource {
	private static final int TICKS_PER_SECOND = 20;

	public final NumberSetting rows = add(new NumberSetting("rows", "Rows", 8, 3, 15, 1, ""));

	/** The network thread counts, the game's thread takes the result once per second. */
	private final Map<String, Integer> counting = new HashMap<>();
	private List<Fact> facts = List.of();
	private int ticks;

	public PacketInspectorModule() {
		super("packet_inspector", "Packet Inspector", "Counts packets live", Category.ONLINE, Icon.CHART);
	}

	/** Called from the network thread. */
	public void onPacket(Packet<?> packet, boolean outgoing) {
		if (isActive()) {
			synchronized (counting) {
				counting.merge((outgoing ? "> " : "< ") + PacketText.nameOf(packet), 1, Integer::sum);
			}
		}
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (++ticks < TICKS_PER_SECOND) {
			return;
		}

		ticks = 0;
		Map<String, Integer> counted;

		synchronized (counting) {
			counted = Map.copyOf(counting);
			counting.clear();
		}

		List<Fact> latest = new ArrayList<>();
		latest.add(new Fact("All", counted.values().stream().mapToInt(Integer::intValue).sum() + " per second"));
		counted.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
						.thenComparing(Map.Entry.comparingByKey())).limit(rows.get().intValue())
				.forEach(entry -> latest.add(new Fact(entry.getKey(), entry.getValue().toString())));
		facts = latest;
	}

	@Override
	public List<Fact> facts() {
		return facts;
	}

	@Override
	protected void onDeactivate() {
		facts = List.of();
		ticks = 0;

		synchronized (counting) {
			counting.clear();
		}
	}
}
