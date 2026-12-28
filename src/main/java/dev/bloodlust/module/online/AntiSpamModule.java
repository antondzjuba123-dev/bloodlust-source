package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.mixin.ChatComponentAccessor;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Puts lines that repeat into one line with a counter, like "message (x3)". */
public final class AntiSpamModule extends Module {
	private static final int MAX_REMEMBERED = 20;

	public final NumberSetting lines = add(new NumberSetting("lines", "Messages to compare", 5, 1, MAX_REMEMBERED, 1,
			" messages"));

	/** The newest first. */
	private final Deque<Seen> recent = new ArrayDeque<>();
	/** The line that was just let through, until we know what it ended up looking like. */
	private @Nullable Seen pending;

	public AntiSpamModule() {
		super("anti_spam", "Anti Spam", "Merges repeated messages", Category.ONLINE, Icon.BAN);
		ChatPipeline.add(ChatPipeline.COLLAPSE, this::collapse);
		ChatPipeline.add(ChatPipeline.REMEMBER, this::remember);
	}

	private static final class Seen {
		final String text;
		int count = 1;
		@Nullable Component shown;

		Seen(String text) {
			this.text = text;
		}
	}

	private Component collapse(Component line, ChatComponent chat, boolean system) {
		pending = null;
		String text = line.getString().strip();

		if (!isActive() || text.isEmpty()) {
			return line;
		}

		int compared = 0;

		for (Iterator<Seen> it = recent.iterator(); it.hasNext() && compared < lines.get(); compared++) {
			Seen seen = it.next();

			if (seen.text.equals(text)) {
				it.remove();
				recent.addFirst(seen);
				seen.count++;
				remove(chat, seen.shown);
				pending = seen;
				return Component.empty().append(line).append(Component.literal(" (x" + seen.count + ")")
						.withStyle(ChatFormatting.GRAY));
			}
		}

		pending = new Seen(text);
		recent.addFirst(pending);

		while (recent.size() > MAX_REMEMBERED) {
			recent.removeLast();
		}

		return line;
	}

	private Component remember(Component line, ChatComponent chat, boolean system) {
		if (pending != null) {
			pending.shown = line;
			pending = null;
		}

		return line;
	}

	/** Takes the old line out of the window, if it is still there. */
	private static void remove(ChatComponent chat, @Nullable Component old) {
		if (old != null && ((ChatComponentAccessor) chat).bloodlust$allMessages().removeIf(message -> message.content() == old)) {
			((ChatComponentAccessor) chat).bloodlust$refresh();
		}
	}

	@Override
	protected void onDeactivate() {
		reset();
	}

	@Override
	protected void onWorldLeft() {
		reset();
	}

	private void reset() {
		recent.clear();
		pending = null;
	}
}
