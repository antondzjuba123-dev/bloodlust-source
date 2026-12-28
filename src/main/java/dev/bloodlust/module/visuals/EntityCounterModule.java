package dev.bloodlust.module.visuals;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.hud.Fact;
import dev.bloodlust.hud.FactSource;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.combat.TargetKind;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

/** A panel with how many of each mob and item are around you. */
public final class EntityCounterModule extends Module implements FactSource {
	private static final int TICKS_BETWEEN_UPDATES = 10;
	private static final String ITEMS = "Items";
	private static final String PLAYERS = "Players";

	public final NumberSetting range = add(new NumberSetting("range", "Range", 32, 8, 128, 8, " blocks"));
	public final NumberSetting shown = add(new NumberSetting("shown", "Show the top", 6, 1, 15, 1, ""));
	public final BooleanSetting grouped = add(new BooleanSetting("grouped", "Group by kind", false));

	private int ticks;
	private List<Fact> facts = List.of();

	public EntityCounterModule() {
		super("entity_counter", "Entity Counter", "Counts mobs and items nearby", Category.VISUALS, Icon.PEOPLE);
		alsoKnownAs("MobCounter", "ItemCounter", "EntityList");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (ticks++ % TICKS_BETWEEN_UPDATES == 0) {
			facts = count(player);
		}
	}

	private List<Fact> count(LocalPlayer player) {
		if (!(player.level() instanceof ClientLevel level)) {
			return List.of();
		}

		Map<String, Integer> counts = new HashMap<>();
		double limit = range.get() * range.get();

		for (Entity entity : level.entitiesForRendering()) {
			if (entity != player && entity.isAlive() && entity.distanceToSqr(player) <= limit) {
				name(entity).ifPresent(name -> counts.merge(name, entity instanceof ItemEntity item ? item.getItem().getCount() : 1,
						Integer::sum));
			}
		}

		List<Fact> result = new ArrayList<>();
		counts.entrySet().stream()
				.sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()).thenComparing(Map.Entry.comparingByKey()))
				.limit(shown.get().longValue())
				.forEach(entry -> result.add(new Fact(entry.getKey(), Integer.toString(entry.getValue()))));
		return result.isEmpty() ? List.of(new Fact("Nothing around", "0")) : result;
	}

	/** What to count this under, or nothing for things like arrows and boats. */
	private Optional<String> name(Entity entity) {
		if (entity instanceof ItemEntity item) {
			return Optional.of(grouped.get() ? ITEMS : item.getItem().getHoverName().getString());
		}

		if (!(entity instanceof LivingEntity living)) {
			return Optional.empty();
		}

		Set<TargetKind> kinds = TargetKind.of(living);

		if (kinds.isEmpty()) {
			return Optional.empty();
		}

		if (!grouped.get() && !(entity instanceof Player)) {
			return Optional.of(entity.getType().getDescription().getString());
		}

		TargetKind first = kinds.stream().min(Comparator.naturalOrder()).orElseThrow();
		return Optional.of(switch (first) {
			case HOSTILE -> "Hostile mobs";
			case NEUTRAL -> "Neutral mobs";
			case PASSIVE -> "Friendly mobs";
			case PLAYERS -> PLAYERS;
		});
	}

	@Override
	protected void onDeactivate() {
		reset();
	}

	@Override
	protected void onWorldLeft() {
		reset();
	}

	private void reset() {
		ticks = 0;
		facts = List.of();
	}

	@Override
	public List<Fact> facts() {
		return facts;
	}
}
