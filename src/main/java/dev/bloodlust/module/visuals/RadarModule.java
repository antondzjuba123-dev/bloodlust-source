package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.combat.TargetKind;
import java.util.EnumSet;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

/** Chooses who shows up on the radar. {@link dev.bloodlust.hud.RadarHud} draws it. */
public final class RadarModule extends Module {
	public final MobFilter filter = new MobFilter(EnumSet.of(TargetKind.HOSTILE, TargetKind.PLAYERS));

	public RadarModule() {
		super("radar", "Radar", "Mobs around you", Category.VISUALS, Icon.RADAR);
		alsoKnownAs("EntityRadar");
		add(filter.kinds);
		add(filter.range);
	}

	/** The colour of this entity's dot, or {@link MobFilter#NONE}. Invisible ones stay hidden. */
	public int colorOf(LocalPlayer player, Entity entity) {
		return isActive() && !entity.isInvisibleTo(player) ? filter.colorOf(entity) : MobFilter.NONE;
	}
}
