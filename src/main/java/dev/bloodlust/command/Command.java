package dev.bloodlust.command;

/**
 * Something you can type in the chat.
 *
 * @param usage what comes after the name, for the list of commands
 */
record Command(String name, String usage, String description, Action action) {
	@FunctionalInterface
	interface Action {
		/** @throws CommandException if it can't be done */
		void run(Arguments arguments);
	}
}
