package dev.bloodlust.hud;

import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.ModuleManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;

/** The modules that are running, in the top right corner. Longest name first; rows slide in and out. */
final class ModuleList {
	private static final float MARGIN = 6;
	private static final float ROW = 12;
	private static final float PADDING = 5;
	private static final float BAR = 2;
	/** Height of the game's status effect icons, in GUI pixels. Harmful effects get a second row. */
	private static final float EFFECT_ROW = 26;

	private final ModuleManager modules;
	private final Map<Module, Smooth> shown = new HashMap<>();

	ModuleList(ModuleManager modules) {
		this.modules = modules;
		modules.all().forEach(module -> shown.put(module, new Smooth(0, 14)));
	}

	void render(Canvas canvas, LocalPlayer player, float seconds) {
		boolean wanted = modules.infoHud.isActive() && modules.infoHud.moduleList.get();
		shown.forEach((module, smooth) -> smooth.update(wanted && belongs(module) ? 1 : 0, seconds));

		List<Row> rows = new ArrayList<>();
		float total = 0;

		for (Module module : modules.all()) {
			float t = shown.get(module).get();

			if (t > 0.01F) {
				rows.add(new Row(module.name(), canvas.textWidth(module.name(), TextStyle.SMALL_STRONG), t));
				total += t * ROW;
			}
		}

		if (rows.isEmpty()) {
			return;
		}

		rows.sort(Comparator.comparingDouble(row -> -row.width));
		float right = canvas.screenWidth() - MARGIN;
		float y = 0;
		canvas.begin(0, MARGIN + canvas.fromGuiPixels(effectRows(player) * EFFECT_ROW));

		for (Row row : rows) {
			float width = (row.width + 2 * PADDING) * row.visibility;
			float height = ROW * row.visibility;
			canvas.setAlpha(row.visibility);
			canvas.rect(right - BAR - width, y, width, height, Theme.HUD);
			canvas.verticalFade(right - BAR, y, BAR, height, Theme.accent(y / total), Theme.accent((y + height) / total));
			canvas.text(row.name, right - BAR - width + PADDING, y + height / 2, TextStyle.SMALL_STRONG,
					Theme.accent((y + height / 2) / total));
			y += height;
		}

		canvas.setAlpha(1);
		canvas.end();
	}

	private boolean belongs(Module module) {
		return module.isActive() && module != modules.infoHud && !module.usesHeldKey();
	}

	/** The game draws status effects in the same corner. The list moves down to make room for them. */
	private static int effectRows(LocalPlayer player) {
		int rows = 0;

		for (MobEffectInstance effect : player.getActiveEffects()) {
			if (effect.showIcon()) {
				rows = Math.max(rows, effect.getEffect().value().isBeneficial() ? 1 : 2);
			}
		}

		return rows;
	}

	/** @param visibility from 0 for gone to 1 for completely there */
	private record Row(String name, float width, float visibility) {
	}
}
