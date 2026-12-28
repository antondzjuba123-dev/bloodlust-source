package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.combat.TargetKind;
import dev.bloodlust.setting.BooleanSetting;
import java.util.EnumSet;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

/** Chooses who gets a readable label through walls. {@link dev.bloodlust.hud.NameTagHud} draws them. */
public final class NameTagsModule extends Module {
	public final MobFilter filter = new MobFilter(EnumSet.of(TargetKind.HOSTILE, TargetKind.PLAYERS));
	public final BooleanSetting health = new BooleanSetting("health", "Health", true);
	public final BooleanSetting distance = new BooleanSetting("distance", "Distance", true);
	public final BooleanSetting gear = new BooleanSetting("gear", "Gear of players", true);

	public NameTagsModule() {
		super("name_tags", "Name Tags", "Names through walls", Category.VISUALS, Icon.TAG);
		alsoKnownAs("HealthTags", "ArmorTags", "CustomNametags");
		add(filter.kinds);
		add(filter.range);
		add(health);
		add(distance);
		add(gear);
	}

	/** The colour of this entity's label, or {@link MobFilter#NONE}. Invisible ones stay hidden. */
	public int colorOf(LocalPlayer player, Entity entity) {
		return isActive() && !entity.isInvisibleTo(player) ? filter.colorOf(entity) : MobFilter.NONE;
	}

	/** Whether the game should leave its own name tag out, because this module already draws one. */
	public boolean replaces(Entity entity) {
		return isActive() && filter.colorOf(entity) != MobFilter.NONE;
	}
}
