package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Draws a line from the middle of the screen to every creature in range. */
public final class TracersModule extends Module {
	private static final float LINE_WIDTH = 2;

	public final MobFilter filter = new MobFilter();

	public TracersModule() {
		super("tracers", "Tracers", "Draws lines to mobs", Category.VISUALS, Icon.ROUTE);
		add(filter.kinds);
		add(filter.range);
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		if (!(player.level() instanceof ClientLevel level)) {
			return;
		}

		Vec3 start = camera.position().add(new Vec3(camera.forwardVector()));

		for (Entity entity : level.entitiesForRendering()) {
			int color = filter.colorOf(entity);

			if (color != MobFilter.NONE) {
				Vec3 middle = entity.getPosition(partialTick).add(0, entity.getBbHeight() / 2, 0);
				Gizmos.line(start, middle, color, LINE_WIDTH).setAlwaysOnTop();
			}
		}
	}
}
