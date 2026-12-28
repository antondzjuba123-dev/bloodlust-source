package dev.bloodlust.module.online;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.Relation;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Warns when a player comes into view or goes out of it, and says how far away they are and what they wear. */
public final class VisualRangeModule extends Module {
	private static final List<EquipmentSlot> ARMOR = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
			EquipmentSlot.FEET);
	private static final List<String> PIECES = List.of("_helmet", "_chestplate", "_leggings", "_boots");
	/** Somebody who is gone for less than this has just stepped behind a chunk border and is not worth a warning. */
	private static final int GONE_TICKS = 2 * DelayedLine.TICKS_PER_SECOND;
	/** A player who left and comes back within this time is not announced again. */
	private static final int AGAIN_TICKS = 15 * DelayedLine.TICKS_PER_SECOND;
	private static final int MAX_PER_TICK = 3;
	private static final float LEAVE_PITCH = 0.7F;

	public final BooleanSetting enter = add(new BooleanSetting("enter", "Comes into view", true));
	public final BooleanSetting leave = add(new BooleanSetting("leave", "Goes out of view", false));
	public final BooleanSetting skipFriends = add(new BooleanSetting("skip_friends", "Skip friends", false));
	public final BooleanSetting skipTeam = add(new BooleanSetting("skip_team", "Skip teammates", false));
	public final BooleanSetting sound = add(new BooleanSetting("sound", "Play a sound", true));
	public final BooleanSetting chat = add(new BooleanSetting("chat", "Write in the chat", true));
	public final BooleanSetting toast = add(new BooleanSetting("toast", "Show a pop-up", false));

	private static final class Seen {
		final String name;
		int lastSeen;
		double distance;
		boolean inView = true;
		/** Skipped players are tracked as well, so that they are not announced when the settings change. */
		boolean quiet;

		Seen(String name, int now) {
			this.name = name;
			this.lastSeen = now;
		}
	}

	private final Map<UUID, Seen> tracked = new HashMap<>();
	private @Nullable ClientLevel lastLevel;
	private int ticks;
	private boolean primed;

	public VisualRangeModule() {
		super("visual_range", "Visual Range", "Warns when players come near", Category.ONLINE, Icon.RADAR);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		ClientLevel level = Minecraft.getInstance().level;

		// Another dimension or world means everybody is new, and nobody has to be announced.
		if (level != lastLevel) {
			reset();
			lastLevel = level;
		}

		ticks++;
		Set<UUID> present = new HashSet<>();
		Map<UUID, Seen> arrived = new LinkedHashMap<>();

		for (AbstractClientPlayer other : level.players()) {
			if (other == player || other.isSpectator()) {
				continue;
			}

			present.add(other.getUUID());
			Seen seen = tracked.get(other.getUUID());

			if (seen == null) {
				seen = new Seen(other.getGameProfile().name(), ticks);
				seen.quiet = skipped(player, other);
				tracked.put(other.getUUID(), seen);
				arrived.put(other.getUUID(), seen);
			} else if (!seen.inView) {
				seen.inView = true;

				if (ticks - seen.lastSeen > AGAIN_TICKS) {
					arrived.put(other.getUUID(), seen);
				}
			}

			seen.lastSeen = ticks;
			seen.distance = player.distanceTo(other);
		}

		List<Seen> departed = new ArrayList<>();

		tracked.forEach((id, seen) -> {
			if (!present.contains(id) && seen.inView && ticks - seen.lastSeen >= GONE_TICKS) {
				seen.inView = false;
				departed.add(seen);
			}
		});

		if (primed) {
			announceArrivals(level, arrived);
			departed.stream().filter(seen -> !seen.quiet).limit(MAX_PER_TICK).forEach(this::announceLeaving);
		}

		primed = true;
		tracked.values().removeIf(seen -> !seen.inView && ticks - seen.lastSeen > AGAIN_TICKS);
	}

	private boolean skipped(LocalPlayer player, Player other) {
		boolean friend = Bloodlust.people().relationOf(other.getGameProfile().name()) == Relation.FRIEND;
		boolean teammate = other.getTeam() != null && other.getTeam() == player.getTeam();
		return friend && skipFriends.get() || teammate && skipTeam.get();
	}

	private void announceArrivals(ClientLevel level, Map<UUID, Seen> arrived) {
		if (!enter.get()) {
			return;
		}

		int shown = 0;

		for (Map.Entry<UUID, Seen> entry : arrived.entrySet()) {
			Seen seen = entry.getValue();

			if (!seen.quiet && shown++ < MAX_PER_TICK && level.getPlayerByUUID(entry.getKey()) != null) {
				Player other = level.getPlayerByUUID(entry.getKey());
				tell("In view: " + seen.name, Math.round(seen.distance) + " blocks away, " + gearOf(other), Theme.WARNING, 1);
			}
		}
	}

	private void announceLeaving(Seen seen) {
		if (leave.get()) {
			tell("Out of view: " + seen.name, "Last seen " + Math.round(seen.distance) + " blocks away", Theme.TEXT_MUTED,
					LEAVE_PITCH);
		}
	}

	private void tell(String title, String detail, int color, float pitch) {
		if (chat.get()) {
			ChatNotice.say(title + ", " + detail, color);
		}

		if (toast.get()) {
			Bloodlust.toasts().tell(icon(), title, detail);
		}

		if (sound.get()) {
			AlertSound.PING.play(pitch);
		}
	}

	/** For example "full netherite, holding a diamond sword". */
	private static String gearOf(Player player) {
		Map<String, Integer> materials = new LinkedHashMap<>();

		for (EquipmentSlot slot : ARMOR) {
			ItemStack stack = player.getItemBySlot(slot);

			if (!stack.isEmpty()) {
				materials.merge(materialOf(stack), 1, Integer::sum);
			}
		}

		String worn;

		if (materials.isEmpty()) {
			worn = "no armour";
		} else if (materials.size() == 1 && materials.values().iterator().next() == ARMOR.size()) {
			worn = "full " + materials.keySet().iterator().next();
		} else {
			List<String> parts = new ArrayList<>();
			materials.forEach((material, count) -> parts.add(count + " " + material));
			worn = String.join(", ", parts);
		}

		ItemStack held = player.getMainHandItem();
		return held.isEmpty() ? worn : worn + ", holding " + held.getHoverName().getString();
	}

	/** "netherite" for a netherite helmet; an elytra stays "elytra". */
	private static String materialOf(ItemStack stack) {
		String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();

		for (String piece : PIECES) {
			if (id.endsWith(piece)) {
				return id.substring(0, id.length() - piece.length()).replace('_', ' ');
			}
		}

		return id.replace('_', ' ');
	}

	@Override
	protected void onDeactivate() {
		reset();
	}

	@Override
	protected void onWorldLeft() {
		reset();
		lastLevel = null;
	}

	private void reset() {
		tracked.clear();
		ticks = 0;
		primed = false;
	}
}
