package dev.bloodlust.gui.render;

import com.mojang.blaze3d.platform.Window;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.mixin.GuiGraphicsAccessor;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

/**
 * Draws the Bloodlust interface in its own units, independent of the game's GUI scale. Everything is snapped to
 * real screen pixels, so shapes and text stay sharp.
 */
public final class Canvas {
	private static final Identifier LOGO = Bloodlust.id("textures/gui/logo.png");
	private static final int LOGO_SIZE = 256;
	// The fonts in assets/bloodlust/font exist for every half step between these two.
	private static final float MIN_SCALE = 1.0F;
	private static final float MAX_SCALE = 8.0F;
	private static final float SMALLEST_READABLE = 1.5F;

	private static final float CAP_HEIGHT = 0.728F;
	/** The game places the text baseline this far below the y coordinate it is given. */
	private static final int BASELINE = 7;
	private static final int ITEM_SIZE = 16;
	private static final int GLOW_RADIUS = 128;

	private final Minecraft minecraft;
	private final GuiGraphics graphics;
	private final Font font;
	private final Window window;
	private final float scale;
	private final int guiScale;
	/** The areas that drawing is limited to, the innermost one first. The game keeps its own list to itself. */
	private final Deque<ScreenRectangle> clips = new ArrayDeque<>();
	private float originX;
	private float originY;
	private float shiftX;
	private float shiftY;
	private boolean inPanel;
	private @Nullable Area covered;
	private float alpha = 1.0F;
	/** How opaque the panel being drawn is, as chosen by the player. Separate from {@link #alpha}, which panels set themselves. */
	private float panelOpacity = 1.0F;

	public Canvas(Minecraft minecraft, GuiGraphics graphics) {
		this.minecraft = minecraft;
		this.graphics = graphics;
		this.font = minecraft.font;
		this.window = minecraft.getWindow();
		this.scale = fitScale(window);
		this.guiScale = window.getGuiScale();
		TextCache.clean();
	}

	/** Screen pixels per canvas unit: comfortable on big screens, as large as fits on small ones. */
	public static float fitScale(Window window) {
		float width = window.getWidth();
		float height = window.getHeight();
		float comfortable = Math.min(width / 860, height / 480) * Bloodlust.appearance().size.get().factor();
		float wanted = Math.max(Math.round(comfortable * 2) / 2.0F, SMALLEST_READABLE);
		float largest = (float) Math.floor(Math.min(width / 500, height / 300) * 2) / 2;
		return Math.clamp(Math.min(wanted, largest), MIN_SCALE, MAX_SCALE);
	}

	public float scale() {
		return scale;
	}

	/** Width of the whole screen in canvas units. */
	public float screenWidth() {
		return window.getWidth() / scale;
	}

	/** Height of the whole screen in canvas units. */
	public float screenHeight() {
		return window.getHeight() / scale;
	}

	/** Converts a length in the game's own GUI pixels, to line up with things the game draws. */
	public float fromGuiPixels(float length) {
		return length * guiScale / scale;
	}

	/** Starts drawing with (0, 0) at the given position, in canvas units. Must be paired with {@link #end()}. */
	public void begin(float x, float y) {
		graphics.pose().pushMatrix();
		graphics.pose().scale(1.0F / guiScale);
		originX = x + shiftX;
		originY = y + shiftY;
	}

	/**
	 * Puts everything from now on above everything before. The game looks for overlaps only within a layer, so this also
	 * makes it much quicker to draw a lot of things that are independent of each other.
	 */
	public void startLayer() {
		graphics.nextStratum();
	}

	/** Moves everything that is drawn until {@link #endPanel()}, and keeps track of where it ends up. */
	public void startPanel(float shiftX, float shiftY) {
		startPanel(shiftX, shiftY, 1);
	}

	/** @param opacity from 0 to 1, for everything in the panel, whatever the panel does with its own transparency */
	public void startPanel(float shiftX, float shiftY, float opacity) {
		startLayer();
		this.shiftX = shiftX;
		this.shiftY = shiftY;
		this.panelOpacity = opacity;
		inPanel = true;
		covered = null;
	}

	/** Returns what the panel covers, or null if nothing was drawn. */
	public @Nullable Area endPanel() {
		shiftX = 0;
		shiftY = 0;
		panelOpacity = 1;
		inPanel = false;
		return covered;
	}

	private void cover(float x, float y, float width, float height) {
		if (inPanel) {
			Area area = new Area(originX + x, originY + y, width, height);
			covered = covered == null ? area : covered.with(area);
		}
	}

	/** Shrinks or grows everything drawn until {@link #end()} around a point. */
	public void zoom(float amount, float centerX, float centerY) {
		float x = (originX + centerX) * scale;
		float y = (originY + centerY) * scale;
		graphics.pose().translate(x, y).scale(amount).translate(-x, -y);
	}

	public void end() {
		graphics.pose().popMatrix();
	}

	/** Transparency for everything drawn from now on. */
	public void setAlpha(float alpha) {
		this.alpha = alpha;
	}

	/** Makes everything more transparent on top of what it already is. Returns the old value, to go back to. */
	public float multiplyAlpha(float factor) {
		float before = alpha;
		alpha *= factor;
		return before;
	}

	private int px(float value) {
		return Math.round((originX + value) * scale);
	}

	private int py(float value) {
		return Math.round((originY + value) * scale);
	}

	private int tint(int color) {
		return Theme.fade(color, alpha * panelOpacity);
	}

	public void clip(float x, float y, float width, float height) {
		int left = px(x);
		int top = py(y);
		int right = px(x + width);
		int bottom = py(y + height);
		graphics.enableScissor(left, top, right, bottom);
		ScreenRectangle area = new ScreenRectangle(left, top, right - left, bottom - top)
				.transformAxisAligned(graphics.pose());
		ScreenRectangle outer = clips.peek();
		clips.push(outer == null ? area
				: Objects.requireNonNullElse(area.intersection(outer), ScreenRectangle.empty()));
	}

	public void unclip() {
		graphics.disableScissor();
		clips.pop();
	}

	/** Whether something is completely outside the area that drawing is limited to. Takes screen pixels. */
	private boolean isClipped(int left, int top, int width, int height) {
		ScreenRectangle clip = clips.peek();
		return clip != null
				&& clip.intersection(new ScreenRectangle(left, top, width, height).transformMaxBounds(graphics.pose())) == null;
	}

	private void submit(Identifier texture, int left, int top, int right, int bottom, int corner, int... colors) {
		boolean visible = false;

		for (int color : colors) {
			visible |= color >>> 24 != 0;
		}

		if (visible && left < right && top < bottom) {
			AbstractTexture picture = minecraft.getTextureManager().getTexture(texture);
			NineSlice shape = NineSlice.of(TextureSetup.singleTexture(picture.getTextureView(), picture.getSampler()),
					new Matrix3x2f(graphics.pose()), left, top, right, bottom, corner, colors, clips.peek());
			((GuiGraphicsAccessor) graphics).bloodlust$renderState().submitGuiElement(shape);
		}
	}

	public void rect(float x, float y, float width, float height, int color) {
		cover(x, y, width, height);
		graphics.fill(px(x), py(y), px(x + width), py(y + height), tint(color));
	}

	public void roundRect(float x, float y, float width, float height, float radius, int color) {
		cover(x, y, width, height);
		int c = tint(color);
		submitRound(x, y, width, height, radius, c, c, c, c);
	}

	/** Converts a rounded rectangle to whole screen pixels and draws it. */
	private void submitRound(float x, float y, float width, float height, float radius, int... colors) {
		int left = px(x);
		int top = py(y);
		int right = Math.max(left, px(x + width));
		int bottom = Math.max(top, py(y + height));
		int corner = Math.clamp(Math.round(radius * scale), 0, Math.min(right - left, bottom - top) / 2);
		submit(ShapeTextures.disc(corner), left, top, right, bottom, corner, colors);
	}

	/** A rounded rectangle with a thin border around the inside of its edge. */
	public void outlinedRoundRect(float x, float y, float width, float height, float radius, int fill, int outline) {
		float line = Math.max(1, Math.round(scale * 0.6F)) / scale;
		roundRect(x, y, width, height, radius, outline);
		roundRect(x + line, y + line, width - 2 * line, height - 2 * line, radius - line, fill);
	}

	/** A rounded rectangle filled with the part of the accent gradient between {@code from} and {@code to}. */
	public void accentRoundRect(float x, float y, float width, float height, float radius, float from, float to) {
		gradientRoundRect(x, y, width, height, radius, from, to, Bloodlust.appearance().palette.get());
	}

	public void gradientRoundRect(float x, float y, float width, float height, float radius, float from, float to,
			Palette palette) {
		float straight = width <= 0 ? 0 : Math.min(Math.min(radius, height / 2) / width, 0.5F);
		submitRound(x, y, width, height, radius, tint(palette.at(from)),
				tint(palette.at(from + (to - from) * straight)), tint(palette.at(to - (to - from) * straight)),
				tint(palette.at(to)));
	}

	/** Fades from one colour at the top to another at the bottom. */
	public void verticalFade(float x, float y, float width, float height, int top, int bottom) {
		graphics.fillGradient(px(x), py(y), px(x + width), py(y + height), tint(top), tint(bottom));
	}

	public void circle(float centerX, float centerY, float radius, int color) {
		roundRect(centerX - radius, centerY - radius, radius * 2, radius * 2, radius, color);
	}

	/** A soft shadow that reaches {@code spread} units outside the given rectangle. */
	public void shadow(float x, float y, float width, float height, float spread, int color) {
		int left = px(x - spread);
		int top = py(y - spread);
		int right = px(x + width + spread);
		int bottom = py(y + height + spread);
		int r = Math.max(1, Math.round(spread * 2 * scale));
		r = Math.min(r, Math.min(right - left, bottom - top) / 2);
		int c = tint(color);
		submit(ShapeTextures.falloff(r), left, top, right, bottom, r, c, c, c, c);
	}

	/** An oval of light that is strongest in the middle and fades out towards its edge. */
	public void glow(float centerX, float centerY, float radiusX, float radiusY, int color) {
		int left = px(centerX - radiusX);
		int top = py(centerY - radiusY);
		int size = ShapeTextures.size(GLOW_RADIUS);
		graphics.blit(RenderPipelines.GUI_TEXTURED, ShapeTextures.falloff(GLOW_RADIUS), left, top, 0, 0,
				px(centerX + radiusX) - left, py(centerY + radiusY) - top, size, size, size, size, tint(color));
	}

	/** The Bloodlust figure, as a square with its top left corner at {@code x}, {@code y}. */
	public void logo(float x, float y, float size, int color) {
		int left = px(x);
		int top = py(y);
		graphics.blit(RenderPipelines.GUI_TEXTURED, LOGO, left, top, 0, 0, px(x + size) - left, py(y + size) - top, LOGO_SIZE,
				LOGO_SIZE, LOGO_SIZE, LOGO_SIZE, tint(color));
	}

	/** Draws text with its capitals centred on {@code centerY}. */
	public void text(String text, float x, float centerY, TextStyle style, int color) {
		int size = pixels(style);
		int baseline = py(centerY) + Math.round(CAP_HEIGHT * size / 2);
		TextCache.Line line = TextCache.line(font, text, style, size);

		if (isClipped(px(x), baseline - 2 * size, (int) line.width() + 1, 3 * size)) {
			return;
		}

		if (line.stretch() == 1) {
			draw(line.characters(), px(x), baseline - BASELINE, color);
		} else {
			graphics.pose().pushMatrix();
			graphics.pose().translate(px(x), baseline - BASELINE * line.stretch()).scale(line.stretch());
			draw(line.characters(), 0, 0, color);
			graphics.pose().popMatrix();
		}
	}

	public void textRight(String text, float right, float centerY, TextStyle style, int color) {
		text(text, right - textWidth(text, style), centerY, style, color);
	}

	public void textCentered(String text, float centerX, float centerY, TextStyle style, int color) {
		text(text, centerX - textWidth(text, style) / 2, centerY, style, color);
	}

	public float textWidth(String text, TextStyle style) {
		return TextCache.line(font, text, style, pixels(style)).width() / scale;
	}

	/** Shortens text with an ellipsis until it fits. */
	public String fit(String text, TextStyle style, float maxWidth) {
		return TextCache.fit(font, text, style, pixels(style), maxWidth * scale);
	}

	private int pixels(TextStyle style) {
		return Math.round(style.size * scale);
	}

	/** Draws an icon of 10 or 12 units, centred on a point. */
	public void icon(Icon icon, float centerX, float centerY, int size, int color) {
		int pixels = Math.round(size * scale);
		int left = px(centerX) - pixels / 2;
		int top = py(centerY) - pixels / 2;

		if (!isClipped(left, top, pixels, pixels)) {
			draw(FormattedCharSequence.forward(icon.glyph, TextCache.fontStyle("icons", pixels)), left,
					top + pixels - BASELINE, color);
		}
	}

	/** Same as {@link #icon}, turned by an angle in radians. */
	public void rotatedIcon(Icon icon, float centerX, float centerY, int size, int color, float angle) {
		int x = px(centerX);
		int y = py(centerY);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y).rotate(angle).translate(-x, -y);
		icon(icon, centerX, centerY, size, color);
		graphics.pose().popMatrix();
	}

	/** Draws an item the way the inventory does, without its count or wear bar. */
	public void item(ItemStack stack, float x, float y, float size) {
		int pixels = Math.round(size * scale);

		if (isClipped(px(x), py(y), pixels, pixels)) {
			return;
		}

		graphics.pose().pushMatrix();
		graphics.pose().translate(px(x), py(y)).scale(size * scale / ITEM_SIZE);
		graphics.renderItem(stack, 0, 0);
		graphics.pose().popMatrix();
	}

	/** Draws the front of a player's head. */
	public void face(PlayerSkin skin, float x, float y, float size) {
		PlayerFaceRenderer.draw(graphics, skin, px(x), py(y), Math.round(size * scale));
	}

	private void draw(FormattedCharSequence characters, int x, int y, int color) {
		graphics.drawString(font, characters, x, y, tint(color), false);
	}
}
