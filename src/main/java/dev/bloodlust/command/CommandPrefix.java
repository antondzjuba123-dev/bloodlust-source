package dev.bloodlust.command;

import dev.bloodlust.setting.Labeled;

/** The character that tells a Bloodlust command from a chat message. */
public enum CommandPrefix implements Labeled {
	DOT(".", "Dot"),
	COMMA(",", "Comma"),
	MINUS("-", "Minus"),
	OFF("", "Off");

	final String text;
	private final String label;

	CommandPrefix(String text, String label) {
		this.text = text;
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}
}
