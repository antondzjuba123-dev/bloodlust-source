package dev.bloodlust.module;

import java.util.Locale;
import java.util.regex.Pattern;

/** Compares names the way people type them: capitals, spaces, dashes and underscores make no difference. */
public final class Names {
	private static final Pattern SEPARATORS = Pattern.compile("[\\s_-]+");

	private Names() {
	}

	public static String plain(String name) {
		return SEPARATORS.matcher(name.toLowerCase(Locale.ROOT)).replaceAll("");
	}

	public static boolean same(String a, String b) {
		return plain(a).equals(plain(b));
	}
}
