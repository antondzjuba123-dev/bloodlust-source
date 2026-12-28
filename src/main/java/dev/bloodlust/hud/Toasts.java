package dev.bloodlust.hud;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.Sounds;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Module;
import java.util.ArrayList;
import java.util.List;

/** Short messages that slide in from the right edge and leave by themselves. */
public final class Toasts {
	private static final float MARGIN = 6;
	static final float HEIGHT = 28;
	private static final float TILE = 18;
	private static final float GAP = 4;
	private static final int MAX_SHOWN = 5;
	private static final float SHORT = 1.6F;
	private static final float LONG = 5;

	/** Newest first. */
	private final List<Toast> toasts = new ArrayList<>();

	/** Tells the player that a key switched a module on or off, unless they don't want to know. */
	public void toggled(Module module) {
		Sounds.toggled(module.isEnabled());

		if (Bloodlust.appearance().notifications.get()) {
			boolean on = module.isEnabled();
			show(new Toast(module.icon(), module.name(), on ? "On" : "Off", on ? Tone.ACCENT : Tone.QUIET, SHORT));
		}
	}

	/** Something the player asked for has happened. */
	public void tell(Icon icon, String title, String detail) {
		show(new Toast(icon, title, detail, Tone.ACCENT, SHORT));
	}

	public void warn(String title, String detail) {
		show(new Toast(Icon.WARNING, title, detail, Tone.WARNING, LONG));
	}

	/** A newer message about the same thing takes the place of the old one. */
	private void show(Toast toast) {
		for (int i = 0; i < toasts.size(); i++) {
			if (toasts.get(i).title.equals(toast.title)) {
				toast.shown.snap(toasts.get(i).shown.get());
				toasts.set(i, toast);
				return;
			}
		}

		toasts.addFirst(toast);

		if (toasts.size() > MAX_SHOWN) {
			toasts.removeLast();
		}
	}

	/**
	 * @param below height that is already taken at the bottom of the screen
	 * @param downwards whether older messages go below newer ones instead of above
	 */
	void render(Canvas canvas, float below, boolean downwards, float seconds) {
		float first = canvas.screenHeight() - MARGIN - below - HEIGHT;
		float taken = 0;

		for (Toast toast : List.copyOf(toasts)) {
			toast.secondsLeft -= seconds;
			float t = toast.shown.update(toast.secondsLeft > 0 ? 1 : 0, seconds);

			if (toast.secondsLeft <= 0 && t < 0.02F) {
				toasts.remove(toast);
				continue;
			}

			draw(canvas, toast, t, downwards ? first + taken : first + HEIGHT * (1 - t) - taken);
			taken += (HEIGHT + GAP) * t;
		}
	}

	private static void draw(Canvas canvas, Toast toast, float t, float y) {
		float text = Math.max(canvas.textWidth(toast.title, TextStyle.STRONG), canvas.textWidth(toast.detail, TextStyle.SMALL));
		float width = 5 + TILE + 7 + text + 10;
		float center = HEIGHT / 2;

		canvas.begin(canvas.screenWidth() - (MARGIN + width) * t, y);
		canvas.setAlpha(t);
		canvas.outlinedRoundRect(0, 0, width, HEIGHT, 6, Theme.HUD, Theme.HUD_OUTLINE);

		switch (toast.tone) {
			case ACCENT -> canvas.accentRoundRect(5, 5, TILE, TILE, 5, 0, 0.5F);
			case QUIET -> canvas.roundRect(5, 5, TILE, TILE, 6, Theme.CONTROL);
			case WARNING -> canvas.roundRect(5, 5, TILE, TILE, 6, Theme.WARNING);
		}

		int iconColor = switch (toast.tone) {
			case ACCENT -> Theme.onAccent();
			case QUIET -> Theme.TEXT_MUTED;
			case WARNING -> Theme.TEXT_ON_ACCENT;
		};
		canvas.icon(toast.icon, 5 + TILE / 2, center, 10, iconColor);
		canvas.text(toast.title, TILE + 12, center - 5, TextStyle.STRONG, Theme.TEXT);
		canvas.text(toast.detail, TILE + 12, center + 6, TextStyle.SMALL,
				toast.tone == Tone.ACCENT ? Theme.highlight() : Theme.TEXT_MUTED);
		canvas.setAlpha(1);
		canvas.end();
	}

	private enum Tone {
		ACCENT, QUIET, WARNING
	}

	private static final class Toast {
		final Icon icon;
		final String title;
		final String detail;
		final Tone tone;
		final Smooth shown = new Smooth(0, 14);
		float secondsLeft;

		Toast(Icon icon, String title, String detail, Tone tone, float seconds) {
			this.icon = icon;
			this.title = title;
			this.detail = detail;
			this.tone = tone;
			this.secondsLeft = seconds * Bloodlust.appearance().notificationTime.get().floatValue();
		}
	}
}
