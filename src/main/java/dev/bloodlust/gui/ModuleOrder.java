package dev.bloodlust.gui;

import dev.bloodlust.module.Module;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** The order of the cards on a page. */
enum ModuleOrder {
	DEFAULT("Default"),
	NAME("A\u2013Z"),
	ON_FIRST("On first");

	final String label;

	ModuleOrder(String label) {
		this.label = label;
	}

	ModuleOrder next() {
		return values()[(ordinal() + 1) % values().length];
	}

	/**
	 * @param on the modules that count as switched on. A snapshot, not the live state, so that a card does not jump away
	 *         from under the mouse the moment it is switched off.
	 */
	List<Module> sort(List<Module> modules, Set<Module> on) {
		return switch (this) {
			case DEFAULT -> modules;
			case NAME -> modules.stream().sorted(Comparator.comparing(module -> module.name().toLowerCase())).toList();
			case ON_FIRST -> modules.stream().sorted(Comparator.comparing((Module module) -> !on.contains(module))).toList();
		};
	}
}
