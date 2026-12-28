package dev.bloodlust.gui.component;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.util.Util;

/** One line of text. It always listens, so there is no need to click on it first. */
public final class TextField {
	private static final int BLINK_MILLIS = 500;

	private final String id;
	private final Icon icon;
	private final String placeholder;
	private final int maxLength;
	private String text = "";

	public TextField(String id, Icon icon, String placeholder, int maxLength) {
		this.id = id;
		this.icon = icon;
		this.placeholder = placeholder;
		this.maxLength = maxLength;
	}

	public String text() {
		return text;
	}

	public boolean isBlank() {
		return text.isBlank();
	}

	public void set(String value) {
		text = value.substring(0, Math.min(value.length(), maxLength)).stripLeading();
	}

	public void draw(Ui ui, float x, float y, float width, float height) {
		Canvas canvas = ui.canvas;
		float centerY = y + height / 2;
		boolean typing = !text.isEmpty();
		canvas.outlinedRoundRect(x, y, width, height, 5, Theme.FIELD, typing ? Theme.primary() : Theme.OUTLINE);
		canvas.icon(icon, x + 13, centerY, 10, typing ? Theme.highlight() : Theme.TEXT_MUTED);
		float textX = x + 23;

		if (!typing) {
			canvas.text(canvas.fit(placeholder, TextStyle.BODY, width - 30), textX, centerY, TextStyle.BODY, Theme.TEXT_MUTED);
			return;
		}

		String shown = canvas.fit(text, TextStyle.BODY, width - 46);
		canvas.text(shown, textX, centerY, TextStyle.BODY, Theme.TEXT);

		if (Util.getMillis() / BLINK_MILLIS % 2 == 0) {
			canvas.rect(textX + canvas.textWidth(shown, TextStyle.BODY) + 1.5F, centerY - 6, 1, 12, Theme.highlight());
		}

		float closeX = x + width - 13;
		boolean hovered = ui.button(id + ":clear", closeX - 9, centerY - 9, 18, 18, button -> text = "");
		canvas.icon(Icon.CLOSE, closeX, centerY, 10, hovered ? Theme.TEXT : Theme.TEXT_MUTED);
	}

	/** Returns true if the key changed the text. */
	public boolean keyPressed(KeyEvent event) {
		String before = text;

		if (event.key() == InputConstants.KEY_BACKSPACE) {
			set(event.hasControlDownWithQuirk() || text.isEmpty()
					? ""
					: text.substring(0, text.offsetByCodePoints(text.length(), -1)));
		} else if (event.isPaste()) {
			set(text + Minecraft.getInstance().keyboardHandler.getClipboard().replaceAll("\\p{Cntrl}", ""));
		}

		return !text.equals(before);
	}

	/** Returns true if the character was added. */
	public boolean charTyped(CharacterEvent event) {
		if (!event.isAllowedChatCharacter()) {
			return false;
		}

		set(text + event.codepointAsString());
		return true;
	}
}
