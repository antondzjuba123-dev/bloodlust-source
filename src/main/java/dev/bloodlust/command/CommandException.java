package dev.bloodlust.command;

/** What the player typed can't be done. The message tells them why. */
final class CommandException extends RuntimeException {
	CommandException(String message) {
		super(message);
	}
}
