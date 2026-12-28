package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.AABB;

/** Sneaks while you lean over an edge and stands up again behind it, so you can build a bridge without falling off. */
public final class EagleModule extends Module {
	/** Waits until this much of the player hangs over the edge, which leaves room to click on the block's side. */
	private static final double OVERHANG = 0.29;
	private static final double DEPTH = 0.6;

	public final BooleanSetting blocksOnly = add(new BooleanSetting("blocks_only", "Only with blocks in hand", true));
	public final BooleanSetting backwardsOnly = add(new BooleanSetting("backwards_only", "Only while walking back", false));

	public EagleModule() {
		super("eagle", "Eagle", "Sneaks at edges for you", Category.WORLD, Icon.CROUCH);
	}

	/** Adds the sneak key at an edge. */
	public Input apply(Input keys) {
		LocalPlayer player = Minecraft.getInstance().player;

		if (!isActive() || player == null || !player.onGround() || player.getAbilities().flying
				|| backwardsOnly.get() && !keys.backward()
				|| blocksOnly.get() && !(player.getMainHandItem().getItem() instanceof BlockItem)) {
			return keys;
		}

		AABB middle = player.getBoundingBox().deflate(OVERHANG, 0, OVERHANG).move(0, -DEPTH, 0);
		return player.level().noCollision(player, middle)
				? new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), true, keys.sprint())
				: keys;
	}
}
