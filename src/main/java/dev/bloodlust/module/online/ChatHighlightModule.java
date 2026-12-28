package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.TextSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.jspecify.annotations.Nullable;

/** Colours your name and the words you chose when they show up in the chat, and plays a sound. */
public final class ChatHighlightModule extends Module {
	private static final int MAX_WORDS_LENGTH = 160;
	private static final int MAX_WORDS = 20;
	/** The part before this is the name of whoever wrote the line. Names are never longer than this. */
	private static final int MAX_SENDER_LENGTH = 48;
	private static final List<String> SENDER_ENDS = List.of("> ", ": ");

	public final TextSetting words = add(new TextSetting("words", "Words", "", "Words, with commas between them",
			MAX_WORDS_LENGTH));
	public final BooleanSetting ownName = add(new BooleanSetting("own_name", "Include your name", true));
	public final ModeSetting<HighlightColor> color = add(new ModeSetting<>("color", "Colour", HighlightColor.GOLD));
	public final ModeSetting<AlertSound> sound = add(new ModeSetting<>("sound", "Sound", AlertSound.PING));

	private String patternFor = "";
	private @Nullable Pattern pattern;

	public ChatHighlightModule() {
		super("chat_highlight", "Chat Highlight", "Marks your name in the chat", Category.ONLINE, Icon.TAG);
		ChatPipeline.add(ChatPipeline.COLOR, this::highlight);
	}

	private Component highlight(Component line, ChatComponent chat, boolean system) {
		LocalPlayer player = Minecraft.getInstance().player;

		if (!isActive() || player == null) {
			return line;
		}

		Pattern wanted = patternOf(player.getGameProfile().name());
		String text = line.getString();

		if (wanted == null) {
			return line;
		}

		List<int[]> found = new ArrayList<>();
		Matcher matcher = wanted.matcher(text).region(startOfMessage(text), text.length());

		while (matcher.find()) {
			found.add(new int[] {matcher.start(), matcher.end()});
		}

		if (found.isEmpty()) {
			return line;
		}

		sound.get().play();
		return paint(line, found);
	}

	/** What you write yourself, and the name above it, is not worth a warning. */
	private static int startOfMessage(String text) {
		String start = text.substring(0, Math.min(text.length(), MAX_SENDER_LENGTH));

		for (String end : SENDER_ENDS) {
			int at = start.indexOf(end);

			if (at >= 0) {
				return at + end.length();
			}
		}

		return 0;
	}

	private @Nullable Pattern patternOf(String yourName) {
		List<String> wanted = new ArrayList<>(words.parts().stream().limit(MAX_WORDS).toList());

		if (ownName.get()) {
			wanted.add(yourName);
		}

		String key = String.join(",", wanted);

		if (!key.equals(patternFor)) {
			patternFor = key;
			pattern = wanted.isEmpty() ? null : Pattern.compile("(?<![\\w])(?:" + wanted.stream()
					.sorted(Comparator.comparingInt(String::length).reversed()).map(Pattern::quote)
					.reduce((a, b) -> a + "|" + b).orElse("") + ")(?![\\w])", Pattern.CASE_INSENSITIVE);
		}

		return pattern;
	}

	/** The same line, with the parts at these places in the new colour. Everything else stays as it was. */
	private Component paint(Component line, List<int[]> found) {
		MutableComponent result = Component.empty();
		int[] offset = {0};
		int rgb = color.get().rgb();

		line.visit((style, piece) -> {
			int from = offset[0];
			int to = from + piece.length();
			int cursor = 0;
			offset[0] = to;

			for (int[] range : found) {
				if (range[1] > from && range[0] < to) {
					int start = Math.max(range[0], from) - from;
					int end = Math.min(range[1], to) - from;
					append(result, piece.substring(cursor, start), style);
					append(result, piece.substring(start, end), style.withColor(rgb).withBold(true));
					cursor = end;
				}
			}

			append(result, piece.substring(cursor), style);
			return Optional.empty();
		}, Style.EMPTY);

		return result;
	}

	private static void append(MutableComponent result, String text, Style style) {
		if (!text.isEmpty()) {
			result.append(Component.literal(text).withStyle(style));
		}
	}
}
