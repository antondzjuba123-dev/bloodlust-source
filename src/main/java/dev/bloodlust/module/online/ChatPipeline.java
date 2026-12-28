package dev.bloodlust.module.online;

import dev.bloodlust.Bloodlust;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Every line on its way into the chat window passes through here, one module after the other. A module adds its step
 * when it is created, so nothing else has to know about it. Called from the chat window mixin, on the game's thread.
 */
public final class ChatPipeline {
	/** Steps that only read the line, as the server wrote it. */
	public static final int WATCH = 0;
	public static final int COLLAPSE = 10;
	public static final int COLOR = 20;
	public static final int STAMP = 30;
	/** Steps that remember what the line finally looked like. */
	public static final int REMEMBER = 100;

	private static final String SYSTEM_TAG = "System";
	private static final List<Entry> STEPS = new CopyOnWriteArrayList<>();

	private ChatPipeline() {
	}

	@FunctionalInterface
	public interface Step {
		/**
		 * @param system true for lines the game itself marks as a message of the server, not of a player
		 * @return the line to show. A step that has no business with it returns it as it is.
		 */
		Component apply(Component line, ChatComponent chat, boolean system);
	}

	private record Entry(int order, Step step) {
	}

	public static void add(int order, Step step) {
		STEPS.add(new Entry(order, step));
		STEPS.sort(Comparator.comparingInt(Entry::order));
	}

	/** What the chat window should really show for this line. */
	public static Component process(Component line, @Nullable GuiMessageTag tag, ChatComponent chat) {
		boolean system = tag != null && SYSTEM_TAG.equals(tag.logTag());
		Component result = line;

		for (Entry entry : STEPS) {
			try {
				result = entry.step().apply(result, chat, system);
			} catch (RuntimeException e) {
				// A bug in one module must never take the chat away.
				Bloodlust.LOGGER.warn("A chat step failed", e);
			}
		}

		return result;
	}
}
