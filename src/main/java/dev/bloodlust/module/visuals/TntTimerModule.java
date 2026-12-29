package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.entity.item.PrimedTnt;

/** Writes above lit TNT how long it takes until it explodes. */
public final class TntTimerModule extends Module {
	private static final float TICKS_PER_SECOND = 20;
	/** How long TNT burns when a player lights it. */
	private static final float USUAL_FUSE = 80;
	private static final float SCALE = 0.45F;
	private static final double ABOVE = 0.4;

	public final NumberSetting range = add(new NumberSetting("range", "Range", 32, 8, 64, 8, " blocks"));
	public final BooleanSetting throughWalls = add(new BooleanSetting("through_walls", "Show through walls", true));

	private List<PrimedTnt> lit = List.of();

	public TntTimerModule() {
		super("tnt_timer", "TNT Timer", "Time until TNT explodes", Category.VISUALS, Icon.BOMB);
		alsoKnownAs("TNTCountdown", "FuseTimer");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		lit = player.level().getEntitiesOfClass(PrimedTnt.class, player.getBoundingBox().inflate(range.get()));
	}

	/** How much lit TNT is being shown. */
	public int found() {
		return lit.size();
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		for (PrimedTnt tnt : lit) {
			if (!tnt.isAlive()) {
				continue;
			}

			float ticks = Math.max(0, tnt.getFuse() - partialTick);
			var text = Gizmos.billboardText(String.format(Locale.ROOT, "%.1f", ticks / TICKS_PER_SECOND),
					tnt.getPosition(partialTick).add(0, tnt.getBbHeight() + ABOVE, 0),
					TextGizmo.Style.forColorAndCentered(Theme.condition(Math.min(1, ticks / USUAL_FUSE))).withScale(SCALE));

			if (throughWalls.get()) {
				text.setAlwaysOnTop();
			}
		}
	}

	@Override
	protected void onDeactivate() {
		lit = List.of();
	}
}
