package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.mixin.MinecraftAccessor;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;

/** Keeps clicking at a steady pace while you hold a mouse button down. Holding it on a block still mines. */
public final class AutoClickerModule extends Module {
	private static final double TICKS_PER_SECOND = 20;

	public final NumberSetting speed = add(new NumberSetting("speed", "Speed", 10, 1, 20, 1, " clicks/s"));
	public final BooleanSetting attack = add(new BooleanSetting("attack", "Attack button", true));
	public final BooleanSetting charged = add(new BooleanSetting("charged", "Wait for a full charge", false));
	public final BooleanSetting use = add(new BooleanSetting("use", "Use button", false));

	private double attacksDue;
	private double usesDue;

	public AutoClickerModule() {
		super("auto_clicker", "Auto Clicker", "Clicks while you hold", Category.COMBAT, Icon.MOUSE);
		charged.showWhen(attack::get);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		MinecraftAccessor mouse = (MinecraftAccessor) minecraft;
		boolean free = minecraft.screen == null && !player.isUsingItem();
		boolean onBlock = minecraft.hitResult != null && minecraft.hitResult.getType() == HitResult.Type.BLOCK;

		if (free && attack.get() && minecraft.options.keyAttack.isDown() && !onBlock) {
			attacksDue += speed.get() / TICKS_PER_SECOND;

			if (attacksDue >= 1 && (!charged.get() || player.getAttackStrengthScale(0.5F) >= 1)) {
				attacksDue = 0;
				mouse.bloodlust$setMissTime(0);
				mouse.bloodlust$attack();
			}
		} else {
			attacksDue = 0;
		}

		if (free && use.get() && minecraft.options.keyUse.isDown()) {
			usesDue += speed.get() / TICKS_PER_SECOND;

			if (usesDue >= 1) {
				usesDue--;
				mouse.bloodlust$use();
			}
		} else {
			usesDue = 0;
		}
	}

	@Override
	protected void onDeactivate() {
		attacksDue = 0;
		usesDue = 0;
	}
}
