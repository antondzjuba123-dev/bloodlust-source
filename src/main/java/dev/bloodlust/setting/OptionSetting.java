package dev.bloodlust.setting;

import java.util.List;

/** A setting shown as a row of chips. Covers both "pick one" and "pick any". */
public interface OptionSetting<E extends Enum<E> & Labeled> {
	List<E> options();

	boolean isSelected(E option);

	void choose(E option);

	/** Goes back to the default. Both kinds of setting get this from {@link Setting}. */
	void reset();
}
