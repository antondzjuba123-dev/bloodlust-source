package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Lets the damage somebody takes float up from them as a number. */
public final class DamageNumbersModule extends Module {
	private static final int LIFE = 25;
	private static final double RISE = 0.04;
	private static final float SCALE = 0.45F;
	private static final float SMALLEST_CHANGE = 0.05F;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 24, 8, 64, 8, " blocks"));
	public final BooleanSetting healing = add(new BooleanSetting("healing", "Show healing too", false));

	private final Deque<Popup> popups = new ArrayDeque<>();
	private Map<LivingEntity, Float> health = new HashMap<>();

	public DamageNumbersModule() {
		super("damage_numbers", "Damage Numbers", "Shows how hard hits are", Category.VISUALS, Icon.HEART);
		alsoKnownAs("DamageParticles");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		popups.removeIf(popup -> ++popup.age >= LIFE);
		Map<LivingEntity, Float> current = new HashMap<>();

		for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class,
				player.getBoundingBox().inflate(range.get()), entity -> entity != player)) {
			float change = entity.getHealth() - health.getOrDefault(entity, entity.getHealth());
			current.put(entity, entity.getHealth());

			if (change < -SMALLEST_CHANGE || change > SMALLEST_CHANGE && healing.get()) {
				popups.addLast(new Popup(placeFor(player, entity), String.format(Locale.ROOT, "%.1f", Math.abs(change)),
						change < 0 ? Theme.DANGER : Theme.GOOD));
			}
		}

		health = current;
	}

	/** A bit to the side each time, so that quick hits don't cover each other. */
	private static Vec3 placeFor(LocalPlayer player, LivingEntity entity) {
		return entity.position().add((player.getRandom().nextDouble() - 0.5) * entity.getBbWidth(),
				entity.getBbHeight() + 0.2, (player.getRandom().nextDouble() - 0.5) * entity.getBbWidth());
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		for (Popup popup : popups) {
			float age = popup.age + partialTick;
			int color = Theme.fade(popup.color, 1 - age / LIFE);
			Gizmos.billboardText(popup.text, popup.start.add(0, age * RISE, 0),
					TextGizmo.Style.forColorAndCentered(color).withScale(SCALE)).setAlwaysOnTop();
		}
	}

	@Override
	protected void onDeactivate() {
		popups.clear();
		health = new HashMap<>();
	}

	private static final class Popup {
		final Vec3 start;
		final String text;
		final int color;
		int age;

		Popup(Vec3 start, String text, int color) {
			this.start = start;
			this.text = text;
			this.color = color;
		}
	}
}
