package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.gui.render.WorldToScreen;
import dev.bloodlust.module.visuals.MobFilter;
import dev.bloodlust.module.visuals.NameTagsModule;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/** A label above every creature Name Tags is told to show, the same size at any distance. */
final class NameTagHud {
	private static final int MAX_LABELS = 40;
	/** Drawing items is slow, and from far away nobody can tell them apart. */
	private static final int MAX_WITH_GEAR = 8;
	private static final float HEIGHT = 14;
	private static final float PADDING = 5;
	private static final float GAP = 5;
	private static final float MAX_NAME_WIDTH = 120;
	private static final float ITEM = 11;
	private static final double ABOVE_HEAD = 0.35;

	private final NameTagsModule options;

	NameTagHud(NameTagsModule options) {
		this.options = options;
	}

	void render(Canvas canvas, LocalPlayer player, float partialTick) {
		if (!options.isActive() || !(player.level() instanceof ClientLevel level)) {
			return;
		}

		List<Label> labels = new ArrayList<>();

		for (Entity entity : level.entitiesForRendering()) {
			int color = options.colorOf(player, entity);

			if (color != MobFilter.NONE && entity instanceof LivingEntity living) {
				Vec3 top = entity.getPosition(partialTick).add(0, entity.getBbHeight() + ABOVE_HEAD, 0);
				WorldToScreen.locate(top).filter(NameTagHud::isOnScreen)
						.ifPresent(spot -> labels.add(new Label(living, spot, color, player.distanceToSqr(entity))));
			}
		}

		labels.sort(Comparator.comparingDouble(Label::distance));

		// The nearest ones are drawn last, so they end up on top.
		for (int i = Math.min(labels.size(), MAX_LABELS) - 1; i >= 0; i--) {
			draw(canvas, player, labels.get(i), i < MAX_WITH_GEAR);
		}
	}

	private static boolean isOnScreen(Vec2 spot) {
		return spot.x >= -0.1F && spot.x <= 1.1F && spot.y >= -0.1F && spot.y <= 1.1F;
	}

	private void draw(Canvas canvas, LocalPlayer player, Label label, boolean withGear) {
		LivingEntity entity = label.entity;
		Vec2 spot = label.spot;
		String name = canvas.fit(entity.getDisplayName().getString(), TextStyle.SMALL_STRONG, MAX_NAME_WIDTH);
		String points = options.health.get() ? Long.toString(Math.round(Math.ceil(entity.getHealth()))) : "";
		String distance = options.distance.get() ? Math.round(player.distanceTo(entity)) + " m" : "";
		float share = Math.clamp(entity.getHealth() / entity.getMaxHealth(), 0.0F, 1.0F);
		float nameWidth = canvas.textWidth(name, TextStyle.SMALL_STRONG);
		float pointsWidth = points.isEmpty() ? 0 : GAP + canvas.textWidth(points, TextStyle.SMALL_STRONG);
		float distanceWidth = distance.isEmpty() ? 0 : GAP + canvas.textWidth(distance, TextStyle.SMALL);
		float width = 2 * PADDING + nameWidth + pointsWidth + distanceWidth;
		float centerY = HEIGHT / 2;

		canvas.begin(spot.x * canvas.screenWidth() - width / 2, spot.y * canvas.screenHeight() - HEIGHT);
		canvas.roundRect(0, 0, width, HEIGHT, 4, Theme.HUD);
		canvas.text(name, PADDING, centerY, TextStyle.SMALL_STRONG, label.color);

		if (!points.isEmpty()) {
			canvas.text(points, PADDING + nameWidth + GAP, centerY, TextStyle.SMALL_STRONG, Theme.condition(share));
			canvas.rect(4, HEIGHT - 1, (width - 8) * share, 1, Theme.condition(share));
		}

		if (!distance.isEmpty()) {
			canvas.text(distance, PADDING + nameWidth + pointsWidth + GAP, centerY, TextStyle.SMALL, Theme.TEXT_MUTED);
		}

		if (withGear && options.gear.get() && entity instanceof Player other) {
			drawGear(canvas, other, width);
		}

		canvas.end();
	}

	private static void drawGear(Canvas canvas, Player player, float width) {
		List<ItemStack> gear = new ArrayList<>();

		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			ItemStack stack = player.getItemBySlot(slot);

			if (!stack.isEmpty()) {
				gear.add(stack);
			}
		}

		float x = (width - gear.size() * ITEM) / 2;

		for (ItemStack stack : gear) {
			canvas.item(stack, x, -ITEM - 2, ITEM);
			x += ITEM;
		}
	}

	/**
	 * Somebody whose name is on the screen.
	 *
	 * @param spot as a share of the screen
	 * @param distance squared
	 */
	private record Label(LivingEntity entity, Vec2 spot, int color, double distance) {
	}
}
