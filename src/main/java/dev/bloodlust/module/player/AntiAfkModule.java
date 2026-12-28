package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.EnumSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Input;

/** Moves a little when you have not touched anything for a while. */
public final class AntiAfkModule extends Module {
	private static final int TICKS_PER_SECOND = 20;
	private static final float TURN_DEGREES = 20;

	public final NumberSetting interval = add(new NumberSetting("interval", "After", 30, 5, 300, 5, " s idle"));
	public final MultiSetting<AfkAction> actions = add(new MultiSetting<>("actions", "Do", AfkAction.class,
			EnumSet.of(AfkAction.JUMP, AfkAction.SWING)));

	private int idleTicks;
	private float lastYaw;
	private float turn = TURN_DEGREES;

	public AntiAfkModule() {
		super("anti_afk", "Anti AFK", "Moves when you are away", Category.PLAYER, Icon.COFFEE);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		idleTicks = isBusy(player) ? 0 : idleTicks + 1;

		if (idleTicks >= interval.get() * TICKS_PER_SECOND) {
			idleTicks = 0;
			act(player);
		}

		lastYaw = player.getYRot();
	}

	private boolean isBusy(LocalPlayer player) {
		Options options = Minecraft.getInstance().options;
		return !player.input.keyPresses.equals(Input.EMPTY) || player.getYRot() != lastYaw
				|| options.keyAttack.isDown() || options.keyUse.isDown();
	}

	private void act(LocalPlayer player) {
		if (actions.isSelected(AfkAction.JUMP) && player.onGround()) {
			player.jumpFromGround();
		}

		if (actions.isSelected(AfkAction.TURN)) {
			player.setYRot(player.getYRot() + turn);
			turn = -turn;
		}

		if (actions.isSelected(AfkAction.SWING)) {
			player.swing(InteractionHand.MAIN_HAND);
		}
	}

	@Override
	protected void onDeactivate() {
		idleTicks = 0;
	}
}
