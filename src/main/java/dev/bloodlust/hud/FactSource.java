package dev.bloodlust.hud;

import java.util.List;

/** A module that only needs a plain panel with rows of text. */
public interface FactSource {
	String name();

	boolean isActive();

	List<Fact> facts();
}
