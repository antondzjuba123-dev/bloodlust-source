package dev.bloodlust.module.player;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;

/** Leaves the world or server before you die. It switches itself off as it does, so that you can come back in. */
public final class AutoLeaveModule extends Module {
	public final NumberSetting health = add(new NumberSetting("health", "Leave when health is", 6, 1, 19, 1, " of 20"));
	public final BooleanSetting trustTotem = add(new BooleanSetting("trust_totem", "Stay while holding a totem", true));

	public AutoLeaveModule() {
		super("auto_leave", "Auto Leave", "Leaves before you die", Category.PLAYER, Icon.LEAVE);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (player.getHealth() > health.get() || trustTotem.get() && holdsTotem(player)) {
			return;
		}

		setEnabled(false);
		Bloodlust.saveConfig();
		int left = Mth.ceil(player.getHealth());
		Minecraft minecraft = Minecraft.getInstance();
		// The other modules still have to finish this tick, and they need the world for it.
		minecraft.schedule(() -> leave(minecraft, left));
	}

	private static boolean holdsTotem(LocalPlayer player) {
		return player.getMainHandItem().is(Items.TOTEM_OF_UNDYING) || player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
	}

	private static void leave(Minecraft minecraft, int healthLeft) {
		if (minecraft.level == null) {
			return;
		}

		Bloodlust.modules().autoReconnect.forget();
		minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);

		if (minecraft.screen != null) {
			minecraft.setScreen(new DisconnectedScreen(minecraft.screen, Component.literal("Auto Leave"),
					Component.literal("You had " + healthLeft + " of 20 health left, so Bloodlust took you out."),
					CommonComponents.GUI_OK));
		}
	}
}
