package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.module.Module;
import org.jspecify.annotations.Nullable;

/** Remembers which module waits for a key, after a click on its key. */
public final class KeyCapture {
	private @Nullable Module waiting;

	boolean isWaiting(Module module) {
		return waiting == module;
	}

	/** The left button starts or stops waiting, the right button takes the key away. */
	void press(Module module, int mouseButton) {
		if (mouseButton == Ui.RIGHT_BUTTON) {
			module.setKey(Module.NO_KEY);
			waiting = null;
		} else {
			waiting = waiting == module ? null : module;
		}
	}

	public boolean isListening() {
		return waiting != null;
	}

	/** Gives the waiting module its new key. */
	public void bind(int key) {
		if (waiting != null) {
			waiting.setKey(key);
		}

		stopListening();
	}

	public void stopListening() {
		waiting = null;
	}

	/** Whether this control belongs to the module that waits for a key. */
	public boolean isControl(String regionId) {
		return waiting != null && regionId.equals(controlId(waiting));
	}

	static String controlId(Module module) {
		return module.id() + ":key";
	}
}
