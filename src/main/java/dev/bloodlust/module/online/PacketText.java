package dev.bloodlust.module.online;

import java.lang.reflect.RecordComponent;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.network.protocol.Packet;

/** Names and contents of packets. Class names are scrambled in the released game, so this goes by the network names. */
final class PacketText {
	private static final int MAX_LENGTH = 300;
	private static final Pattern CONTROL = Pattern.compile("\\p{Cntrl}");
	private static final ClassValue<RecordComponent[]> COMPONENTS = new ClassValue<>() {
		@Override
		protected RecordComponent[] computeValue(Class<?> type) {
			return type.getRecordComponents();
		}
	};
	/** These can hold passwords typed into a login command, or keys that let somebody in. */
	private static final List<String> PRIVATE = List.of("chat", "command", "cookie", "key", "transfer", "payload");

	private PacketText() {
	}

	static String nameOf(Packet<?> packet) {
		return packet.type().id().getPath();
	}

	/** The values inside, or nothing if the packet does not offer them or they are private. */
	static String valuesOf(Packet<?> packet) {
		String name = nameOf(packet);

		if (!packet.getClass().isRecord() || PRIVATE.stream().anyMatch(name::contains)) {
			return "";
		}

		StringBuilder text = new StringBuilder(" [");

		// Runs for every packet, so it stops as soon as there is enough, and remembers the parts of each kind of packet.
		for (RecordComponent component : COMPONENTS.get(packet.getClass())) {
			if (text.length() > MAX_LENGTH) {
				break;
			}

			if (text.length() > 2) {
				text.append(", ");
			}

			String value;

			try {
				value = String.valueOf(component.getAccessor().invoke(packet));
			} catch (ReflectiveOperationException | RuntimeException e) {
				value = "?";
			}

			text.append(value, 0, Math.min(value.length(), MAX_LENGTH));
		}

		String clean = CONTROL.matcher(text.append(']')).replaceAll(" ");
		return clean.length() <= MAX_LENGTH ? clean : clean.substring(0, MAX_LENGTH) + "...";
	}
}