package dev.bloodlust.gui.component;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.setting.TextSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

/** A line of text. Click on it to type, and press Enter or click somewhere else when you are done. */
public final class TextRow extends SettingRow {
	private static final float LABEL_HEIGHT = 14;
	private static final float FIELD_HEIGHT = 18;
	private static final float GAP = 4;
	private static final int BLINK_MILLIS = 500;

	/** The row that gets what is typed. There is only one keyboard, so there is only one of these. */
	private static @Nullable TextRow typing;

	private final TextSetting setting;

	TextRow(String id, TextSetting setting) {
		super(id);
		this.setting = setting;
	}

	public static boolean isTyping() {
		return typing != null;
	}

	/** Whether this control is the row that is being typed in. */
	public static boolean isTypingIn(String regionId) {
		return typing != null && typing.id.equals(regionId);
	}

	public static void stopTyping() {
		typing = null;
	}

	public static void keyPressed(KeyEvent event) {
		if (typing == null) {
			return;
		}

		TextSetting setting = typing.setting;
		String text = setting.get();

		switch (event.key()) {
			case InputConstants.KEY_ESCAPE, InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> stopTyping();
			case InputConstants.KEY_BACKSPACE -> setting.set(event.hasControlDownWithQuirk() || text.isEmpty()
					? ""
					: text.substring(0, text.offsetByCodePoints(text.length(), -1)));
			default -> {
				if (event.isPaste()) {
					setting.set(text + Minecraft.getInstance().keyboardHandler.getClipboard());
				}
			}
		}
	}

	public static void charTyped(CharacterEvent event) {
		if (typing != null && event.isAllowedChatCharacter()) {
			typing.setting.set(typing.setting.get() + event.codepointAsString());
		}
	}

	@Override
	public float height(Canvas canvas, float width) {
		return LABEL_HEIGHT + FIELD_HEIGHT + GAP;
	}

	@Override
	public void draw(Ui ui, float x, float y, float width) {
		Canvas canvas = ui.canvas;
		canvas.text(setting.name(), x, y + LABEL_HEIGHT / 2, TextStyle.SMALL, Theme.TEXT_MUTED);

		float top = y + LABEL_HEIGHT;
		float centerY = top + FIELD_HEIGHT / 2;
		boolean active = typing == this;
		boolean hovered = ui.button(id, x, top, width, FIELD_HEIGHT, button -> press(button));
		canvas.outlinedRoundRect(x, top, width, FIELD_HEIGHT, 6, Theme.FIELD,
				active ? Theme.primary() : hovered ? Theme.OUTLINE_HOVER : Theme.OUTLINE);

		if (hovered) {
			ui.hint("Click to type, right-click to go back to the default");
		}

		boolean empty = setting.get().isEmpty();
		String shown = canvas.fit(empty ? setting.placeholder() : setting.get(), TextStyle.SMALL, width - 16);

		if (!empty || !active) {
			canvas.text(shown, x + 7, centerY, TextStyle.SMALL, empty ? Theme.TEXT_MUTED : Theme.TEXT);
		}

		if (active && Util.getMillis() / BLINK_MILLIS % 2 == 0) {
			float end = empty ? 0 : canvas.textWidth(shown, TextStyle.SMALL) + 1.5F;
			canvas.rect(x + 7 + end, centerY - 5, 1, 10, Theme.highlight());
		}
	}

	private void press(int button) {
		if (button == Ui.RIGHT_BUTTON) {
			setting.reset();
		} else {
			typing = this;
		}
	}
}
