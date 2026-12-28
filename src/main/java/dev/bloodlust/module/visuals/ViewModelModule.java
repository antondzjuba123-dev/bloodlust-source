package dev.bloodlust.module.visuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

/** Moves, resizes and tilts the hand and the item in it on your screen. Each hand has its own settings. */
public final class ViewModelModule extends Module {
	/** Where the game puts a hand that rests, sideways, up and away from the camera. */
	private static final float REST_SIDE = 0.56F;
	private static final float REST_UP = -0.52F;
	private static final float REST_AWAY = -0.72F;
	private static final float PER_UNIT = 100;

	public final Hand mainHand = new Hand("main", "Main hand ");
	public final Hand offHand = new Hand("off", "Off hand ");

	public ViewModelModule() {
		super("view_model", "View Model", "Moves and resizes your hands", Category.VISUALS, Icon.HAND);
		alsoKnownAs("HandPosition", "ItemPosition", "Viewmodel", "HeldItemSize");
		for (Hand hand : new Hand[] {mainHand, offHand}) {
			add(hand.right);
			add(hand.up);
			add(hand.away);
			add(hand.scale);
			add(hand.tilt);
		}
	}

	/** Moves everything that is drawn for this hand from now on. The caller keeps the stack's other transformations. */
	public void apply(PoseStack pose, InteractionHand hand, HumanoidArm side) {
		if (!isActive()) {
			return;
		}

		Hand settings = hand == InteractionHand.MAIN_HAND ? mainHand : offHand;
		float scale = settings.scale.get().floatValue();
		float x = settings.right.get().floatValue() / PER_UNIT;
		float y = settings.up.get().floatValue() / PER_UNIT;
		float z = settings.away.get().floatValue() / PER_UNIT;
		float tilt = settings.tilt.get().floatValue();

		if (x == 0 && y == 0 && z == 0 && scale == 1 && tilt == 0) {
			return;
		}

		float mirror = side == HumanoidArm.RIGHT ? 1 : -1;
		// Grow and turn around the place where the hand rests, so that it does not slide away.
		pose.translate(x, y, -z);
		pose.translate(mirror * REST_SIDE, REST_UP, REST_AWAY);
		pose.scale(scale, scale, scale);
		pose.mulPose(Axis.ZP.rotationDegrees(mirror * tilt));
		pose.translate(-mirror * REST_SIDE, -REST_UP, -REST_AWAY);
	}

	/** The settings of one hand. */
	public static final class Hand {
		public final NumberSetting right;
		public final NumberSetting up;
		public final NumberSetting away;
		public final NumberSetting scale;
		public final NumberSetting tilt;

		private Hand(String id, String label) {
			right = new NumberSetting(id + "_right", label + "to the right", 0, -100, 100, 1, "");
			up = new NumberSetting(id + "_up", label + "up", 0, -100, 100, 1, "");
			away = new NumberSetting(id + "_away", label + "further away", 0, -100, 100, 1, "");
			scale = new NumberSetting(id + "_scale", label + "size", 1, 0.2, 2.5, 0.1, "x");
			tilt = new NumberSetting(id + "_tilt", label + "tilt", 0, -90, 90, 1, "\u00B0");
		}
	}
}
