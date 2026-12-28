package dev.bloodlust.module.movement;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Places a water bucket just before you hit the ground after a long fall, then picks the water up again. For a moment
 * your view turns to the water, and it goes back right away. Needs a water bucket in the hotbar or off hand.
 */
public final class SafeClutchModule extends Module {
	private static final int NOT_FOUND = -1;
	/** Water is a source block in the middle of its block, a little lower than the top. */
	private static final double WATER_TOP = 0.8;
	/** Keeps the water a little closer than the farthest point the server would still accept. */
	private static final double REACH_MARGIN = 0.3;
	private static final int TICKS_BETWEEN_TRIES = 10;
	private static final int GIVE_UP_TICKS = 80;
	private static final double FALLING = -0.3;

	public final NumberSetting distance = add(new NumberSetting("distance", "Minimum fall", 8, 4, 40, 1, " blocks"));
	public final BooleanSetting pickUp = add(new BooleanSetting("pick_up", "Pick the water up again", true));

	private final FlyModule fly;
	private final NoFallModule noFall;
	private final HotbarSwitch hotbar = new HotbarSwitch();
	private @Nullable BlockPos water;
	private int waited;
	private int lastTry = -TICKS_BETWEEN_TRIES;

	public SafeClutchModule(FlyModule fly, NoFallModule noFall) {
		super("safe_clutch", "Safe Clutch", "Water bucket before a hard landing", Category.MOVEMENT, Icon.DROPLETS);
		this.fly = fly;
		this.noFall = noFall;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (Minecraft.getInstance().gameMode == null) {
			return;
		}

		if (water != null) {
			collect(player, water);
		} else if (isFallingHard(player) && player.tickCount - lastTry >= TICKS_BETWEEN_TRIES) {
			lastTry = player.tickCount;
			placeWater(player);
		}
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
		water = null;
		waited = 0;
		lastTry = -TICKS_BETWEEN_TRIES;
		hotbar.forget();
	}

	private boolean isFallingHard(LocalPlayer player) {
		return !player.onGround() && player.getDeltaMovement().y < FALLING && player.fallDistance >= distance.get()
				&& !noFall.isActive() && !fly.isActive() && Minecraft.getInstance().screen == null
				&& !player.getAbilities().flying && !player.isFallFlying() && !player.isInWater() && !player.isInLava()
				&& !player.onClimbable() && !player.isPassenger() && !player.hasEffect(MobEffects.SLOW_FALLING);
	}

	private void placeWater(LocalPlayer player) {
		int slot = find(player, Items.WATER_BUCKET);
		Level level = player.level();
		Vec3 eye = player.getEyePosition();
		double reach = player.blockInteractionRange() - REACH_MARGIN;
		BlockHitResult ground = level.clip(
				new ClipContext(eye, eye.add(0, -reach, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, player));

		if (slot == NOT_FOUND || ground.getType() != HitResult.Type.BLOCK) {
			return;
		}

		BlockPos landing = ground.getBlockPos().above();

		// Water on top of water or lava does nothing, and plants and webs already soften the fall.
		if (!level.getFluidState(ground.getBlockPos()).isEmpty()
				|| level.getBlockState(ground.getBlockPos()).is(BlockTags.FALL_DAMAGE_RESETTING)
				|| level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, landing)) {
			return;
		}

		Vec3 below = eye.add(0, -1, 0);

		if (use(player, slot, below)) {
			water = pickUp.get() ? landing : null;
			waited = 0;
		}
	}

	/** Takes the water back once you have landed in it. */
	private void collect(LocalPlayer player, BlockPos placed) {
		waited++;

		if (waited > GIVE_UP_TICKS || !player.level().getFluidState(placed).isSource() && waited > 5) {
			reset();
			return;
		}

		Vec3 target = Vec3.atBottomCenterOf(placed).add(0, WATER_TOP, 0);
		boolean settled = player.onGround() || player.isInWater();
		int slot = find(player, Items.BUCKET);

		if (settled && slot != NOT_FOUND && player.level().getFluidState(placed).isSource()
				&& player.getEyePosition().distanceTo(target) <= player.blockInteractionRange() - REACH_MARGIN
				&& use(player, slot, target)) {
			reset();
		}
	}

	/** Uses the item in this slot while looking at the target, then looks back where you were looking. */
	private boolean use(LocalPlayer player, int slot, Vec3 target) {
		boolean offHand = slot == Inventory.SLOT_OFFHAND;
		InteractionHand hand = offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		float yaw = player.getYRot();
		float pitch = player.getXRot();
		Vec3 line = target.subtract(player.getEyePosition());

		if (!offHand) {
			hotbar.to(player, slot);
		}

		// Looking straight down has no direction to turn to, so the view only tilts.
		if (Math.hypot(line.x, line.z) > 1.0E-3) {
			player.setYRot((float) Math.toDegrees(Math.atan2(-line.x, line.z)));
		}

		player.setXRot((float) -Math.toDegrees(Math.atan2(line.y, Math.hypot(line.x, line.z))));
		boolean used = Minecraft.getInstance().gameMode.useItem(player, hand).consumesAction();
		player.setYRot(yaw);
		player.setXRot(pitch);
		hotbar.back(player);

		if (used) {
			player.swing(hand);
		}

		return used;
	}

	/** The held item if it fits, then the rest of the hotbar, then the off hand. */
	private static int find(LocalPlayer player, Item item) {
		Inventory inventory = player.getInventory();

		if (inventory.getSelectedItem().is(item)) {
			return inventory.getSelectedSlot();
		}

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			if (inventory.getItem(slot).is(item)) {
				return slot;
			}
		}

		return inventory.getItem(Inventory.SLOT_OFFHAND).is(item) ? Inventory.SLOT_OFFHAND : NOT_FOUND;
	}
}
