package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.TextSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

/** Swaps your own name for other text wherever the game writes it on your screen. Only you see the change. */
public final class NameProtectModule extends Module {
	private static final int LONGEST_NAME = 32;
	private static final String FALLBACK = "Player";

	public final TextSetting replacement = add(new TextSetting("name", "Show as", FALLBACK, FALLBACK, LONGEST_NAME));

	/** The name that was looked for last, with what finds it. The game draws text from more than one thread. */
	private volatile Looking looking = new Looking("", Pattern.compile("(?!)"));

	public NameProtectModule() {
		super("name_protect", "Name Protect", "Hides your name from recordings", Category.VISUALS, Icon.HIDDEN);
		alsoKnownAs("Streamer Mode", "HideName", "NameHider", "StreamerMode");
	}

	/** Returns the text with your name replaced, or the very same text if your name is not in it. */
	public FormattedText protect(FormattedText text) {
		if (!isActive()) {
			return text;
		}

		String real = Minecraft.getInstance().getUser().getName();

		if (real.isEmpty()) {
			return text;
		}

		Pattern name = lookFor(real);

		if (text.visit(part -> name.matcher(part).find() ? Optional.of(true) : Optional.empty()).isEmpty()) {
			return text;
		}

		String instead = Matcher.quoteReplacement(replacement.isBlank() ? FALLBACK : replacement.get());
		List<FormattedText> parts = new ArrayList<>();
		text.visit((style, part) -> {
			parts.add(FormattedText.of(name.matcher(part).replaceAll(instead), style));
			return Optional.empty();
		}, Style.EMPTY);
		return FormattedText.composite(parts);
	}

	private Pattern lookFor(String name) {
		Looking known = looking;

		if (!known.name.equals(name)) {
			known = new Looking(name, Pattern.compile(Pattern.quote(name), Pattern.CASE_INSENSITIVE));
			looking = known;
		}

		return known.pattern;
	}

	private record Looking(String name, Pattern pattern) {
	}
}
