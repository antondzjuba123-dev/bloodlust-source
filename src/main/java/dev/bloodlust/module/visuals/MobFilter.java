package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.Relation;
import dev.bloodlust.module.combat.TargetKind;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** Which creatures to show, and in which colour. Mob Outlines, Tracers and Name Tags each have their own. */
public final class MobFilter {
	public static final int NONE = 0;
	/** Completely transparent like {@link #NONE}, so this can't be the colour of anything either. */
	private static final int UNKNOWN = 1;

	public final MultiSetting<TargetKind> kinds;
	public final NumberSetting range = new NumberSetting("range", "Range", 64, 8, 128, 8, " blocks");

	/** Colours by the number of the entity. */
	private final Int2IntMap known = new Int2IntOpenHashMap();
	private @Nullable LocalPlayer knownFor;
	private int knownAt;

	MobFilter() {
		this(EnumSet.of(TargetKind.HOSTILE));
	}

	MobFilter(Set<TargetKind> shownAtFirst) {
		kinds = new MultiSetting<>("targets", "Show", TargetKind.class, shownAtFirst);
		known.defaultReturnValue(UNKNOWN);
	}

	/**
	 * The colour for this entity, or {@link #NONE} if it should not be shown. The game asks several times per frame for
	 * every mob around, so the answer is good for a whole tick.
	 */
	int colorOf(Entity entity) {
		LocalPlayer player = Minecraft.getInstance().player;

		// In your own world, the server has a copy of every mob and can ask from its own thread.
		if (player == null || !(entity instanceof LivingEntity living) || entity.level() != player.level()) {
			return NONE;
		}

		if (player != knownFor || player.tickCount != knownAt) {
			known.clear();
			knownFor = player;
			knownAt = player.tickCount;
		}

		int color = known.get(entity.getId());

		if (color == UNKNOWN) {
			color = find(living);
			known.put(entity.getId(), color);
		}

		return color;
	}

	private int find(LivingEntity entity) {
		if (!entity.isAlive() || !isInRange(entity)) {
			return NONE;
		}

		TargetKind first = null;
		boolean selected = false;

		for (TargetKind kind : TargetKind.of(entity)) {
			first = first == null || kind.compareTo(first) < 0 ? kind : first;
			selected |= kinds.isSelected(kind);
		}

		if (!selected) {
			return NONE;
		}

		Relation relation = Bloodlust.people().relationOf(entity);
		return relation != null ? relation.color() : first.color();
	}

	boolean isInRange(Entity entity) {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && entity != player && entity.distanceToSqr(player) <= range.get() * range.get();
	}
}