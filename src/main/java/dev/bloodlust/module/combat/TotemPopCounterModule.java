package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** Counts the totems of undying that other players use near you, and says so in the chat. */
public final class TotemPopCounterModule extends Module {
	public final NumberSetting range = add(new NumberSetting("range", "Range", 64, 8, 128, 4, " blocks"));
	public final BooleanSetting announce = add(new BooleanSetting("announce", "Tell me in the chat", true));
	public final BooleanSetting showCount = add(new BooleanSetting("show_count", "Show each player's count", true));
	public final BooleanSetting resetOnDeath = add(new BooleanSetting("reset_on_death", "Start again when they die", true));

	private final Map<UUID, Integer> pops = new HashMap<>();

	public TotemPopCounterModule() {
		super("totem_pop_counter", "Totem Pop Counter", "Counts the totems other players use", Category.COMBAT, Icon.SKULL);
		alsoKnownAs("PopCounter", "TotemPops");
	}

	/** How many totems this player has used since the count started. */
	public int popsOf(Player player) {
		return pops.getOrDefault(player.getUUID(), 0);
	}

	/** Called when the game tells the client that this player's totem just saved them. */
	public void onTotemPop(Player popped) {
		LocalPlayer self = Minecraft.getInstance().player;

		if (!isActive() || self == null || popped == self || popped.distanceTo(self) > range.get()) {
			return;
		}

		int count = pops.merge(popped.getUUID(), 1, Integer::sum);

		if (announce.get()) {
			Component name = popped.getDisplayName().copy().withStyle(ChatFormatting.WHITE);
			Component message = Component.empty().append(name)
					.append(Component.literal(" used a totem").withStyle(ChatFormatting.GOLD));

			if (showCount.get()) {
				message = message.copy().append(Component.literal(" (" + count + ")").withStyle(ChatFormatting.GRAY));
			}

			self.displayClientMessage(message, false);
		}
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (!resetOnDeath.get() || pops.isEmpty()) {
			return;
		}

		Iterator<UUID> ids = pops.keySet().iterator();

		while (ids.hasNext()) {
			Player other = player.level().getPlayerByUUID(ids.next());

			if (other != null && other.isDeadOrDying()) {
				ids.remove();
			}
		}
	}

	@Override
	protected void onDeactivate() {
		pops.clear();
	}

	@Override
	protected void onWorldLeft() {
		pops.clear();
	}
}
