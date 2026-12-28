package dev.bloodlust.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** The words after the name of a command. Whoever needs some takes them from the front. */
final class Arguments {
	private final List<String> words = new ArrayList<>();

	Arguments(String text) {
		if (!text.isBlank()) {
			words.addAll(List.of(text.strip().split("\\s+")));
		}
	}

	boolean isEmpty() {
		return words.isEmpty();
	}

	/** Takes one word. {@code what} says what it stands for, in case it is missing. */
	String next(String what) {
		if (words.isEmpty()) {
			throw new CommandException("The " + what + " is missing");
		}

		return words.removeFirst();
	}

	/** Takes the next word only if it is this one. */
	boolean take(String word) {
		boolean matches = !words.isEmpty() && words.getFirst().equalsIgnoreCase(word);

		if (matches) {
			words.removeFirst();
		}

		return matches;
	}

	/** Takes everything that is left. */
	String rest() {
		String rest = String.join(" ", words);
		words.clear();
		return rest;
	}

	/** Takes as many words as make up a name that is known. Names can have spaces in them. */
	<T> T named(String what, Function<String, Optional<T>> finder) {
		for (int length = words.size(); length > 0; length--) {
			List<String> name = words.subList(0, length);
			Optional<T> found = finder.apply(String.join(" ", name));

			if (found.isPresent()) {
				name.clear();
				return found.get();
			}
		}

		throw new CommandException(words.isEmpty() ? "Say which " + what : "There is no " + what + " called " + words.getFirst());
	}
}
