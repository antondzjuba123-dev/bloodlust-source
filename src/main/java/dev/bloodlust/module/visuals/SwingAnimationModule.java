package dev.bloodlust.module.visuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

/** Makes your own swing slower or faster, and can hold the item up like the old block-hit while you swing. */
public final class SwingAnimationModule extends Module {
	private static final int SHORTEST_SWING = 2;

	public final NumberSetting speed = add(new NumberSetting("speed", "Swing speed", 1, 0.3, 3, 0.1, "x"));
	public final BooleanSetting ignoreEffects = add(new BooleanSetting("ignore_effects", "Ignore haste and fatigue", false));
	public final BooleanSetting blockHit = add(new BooleanSetting("block_hit", "Block-hit while swinging", false));

	public SwingAnimationModule() {
		super("swing_animation", "Swing Animation", "Slower, faster or old-style swings", Category.VISUALS, Icon.SWORD);
		alsoKnownAs("SwingSpeed", "OldAnimations", "BlockHit", "1.8Animations");
	}

	/**
	 * How many ticks your own swing lasts. This only changes how the swing looks and how soon you can swing again to
	 * show it: how often you can attack is up to the server.
	 *
	 * @param vanilla what the game would use, with haste and fatigue
	 */
	public int duration(LocalPlayer player, int vanilla) {
		if (!isActive()) {
			return vanilla;
		}

		int base = ignoreEffects.get() ? player.getMainHandItem().getSwingAnimation().duration() : vanilla;
		return Math.max(SHORTEST_SWING, Math.round(base / speed.get().floatValue()));
	}

	/** Tips the item back while you swing and hold the use button, as it was done when swords could block. */
	public void blockPose(PoseStack pose, LocalPlayer player, InteractionHand hand, HumanoidArm side) {
		if (!isActive() || !blockHit.get() || hand != InteractionHand.MAIN_HAND || !player.swinging
				|| player.isUsingItem() || player.getMainHandItem().isEmpty()
				|| !Minecraft.getInstance().options.keyUse.isDown()) {
			return;
		}

		float mirror = side == HumanoidArm.RIGHT ? 1 : -1;
		pose.translate(mirror * -0.1F, 0.05F, 0.05F);
		pose.mulPose(Axis.YP.rotationDegrees(mirror * 25));
		pose.mulPose(Axis.XP.rotationDegrees(-20));
	}
}
