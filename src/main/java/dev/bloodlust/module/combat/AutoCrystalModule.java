package dev.bloodlust.module.combat;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Puts end crystals next to a target and sets them off, unless that would hurt you too much. */
public final class AutoCrystalModule extends Module {
	private static final double EXPLOSION_REACH = 12;
	private static final int NOT_FOUND = -1;
	/** Each of these sends dozens of rays through the world. The best spots are tried first. */
	private static final int MAX_EXACT_PER_TICK = 30;

	public final NumberSetting range = add(new NumberSetting("range", "Target range", 10, 4, 16, 1, " blocks"));
	public final NumberSetting minDamage = add(new NumberSetting("min_damage", "Least damage to them", 6, 1, 40, 1, ""));
	public final NumberSetting maxSelfDamage = add(new NumberSetting("max_self_damage", "Most damage to you", 8, 0, 40, 1, ""));
	public final NumberSetting delay = add(new NumberSetting("delay", "Delay", 2, 1, 20, 1, " ticks"));
	public final BooleanSetting place = add(new BooleanSetting("place", "Place crystals", true));
	public final BooleanSetting switchItem = add(new BooleanSetting("switch", "Take crystals from the hotbar", true));
	public final TargetRules rules = new TargetRules();

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private int pause;

	public AutoCrystalModule() {
		super("auto_crystal", "Auto Crystal", "Fights with end crystals", Category.COMBAT, Icon.BOMB);
		switchItem.showWhen(place::get);
		add(rules.kinds);
		add(rules.needsSight);
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (pause > 0) {
			pause--;
			return;
		}

		if (minecraft.screen != null || minecraft.gameMode == null || player.isUsingItem() || player.isHandsBusy()) {
			return;
		}

		Optional<LivingEntity> target = rules.find(player, range.get(), TargetPriority.SMART);

		if (target.isEmpty()) {
			hotbar.back(player);
		} else if (setOff(minecraft, player, target.get()) || place.get() && place(minecraft, player, target.get())) {
			pause = delay.get().intValue();
		}
	}

	private boolean setOff(Minecraft minecraft, LocalPlayer player, LivingEntity target) {
		double reach = player.entityInteractionRange();
		Vec3 eye = player.getEyePosition();
		EndCrystal best = null;
		double bestDamage = 0;

		for (EndCrystal crystal : player.level().getEntitiesOfClass(EndCrystal.class,
				player.getBoundingBox().inflate(reach + 1),
				crystal -> crystal.isAlive() && crystal.getBoundingBox().distanceToSqr(eye) <= reach * reach)) {
			Vec3 spot = crystal.position();
			double most = mostDamage(target, spot);

			if (most < minDamage.get() || best != null && most <= bestDamage) {
				continue;
			}

			double damage = damage(target, spot);

			if ((best == null || damage > bestDamage) && damage >= minDamage.get() && isSafe(player, spot)) {
				best = crystal;
				bestDamage = damage;
			}
		}

		if (best != null) {
			minecraft.gameMode.attack(player, best);
			player.swing(InteractionHand.MAIN_HAND);
		}

		return best != null;
	}

	private boolean place(Minecraft minecraft, LocalPlayer player, LivingEntity target) {
		InteractionHand hand = player.getOffhandItem().is(Items.END_CRYSTAL) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		int slot = hand == InteractionHand.OFF_HAND ? NOT_FOUND : findCrystals(player);

		if (hand == InteractionHand.MAIN_HAND && slot == NOT_FOUND) {
			return false;
		}

		double reach = player.blockInteractionRange();
		Vec3 eye = player.getEyePosition();
		BlockPos center = BlockPos.containing(eye);
		int radius = (int) Math.ceil(reach);
		List<Spot> spots = new ArrayList<>();

		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
			if (pos.distToCenterSqr(eye) <= reach * reach && isCrystalBase(player.level(), pos)) {
				Vec3 crystal = Vec3.atBottomCenterOf(pos.above());
				double most = mostDamage(target, crystal);

				if (most >= minDamage.get()) {
					spots.add(new Spot(pos.immutable(), crystal, most));
				}
			}
		}

		spots.sort(Comparator.comparingDouble(Spot::most).reversed());
		BlockPos best = null;
		double bestDamage = 0;
		int exact = 0;

		for (Spot spot : spots) {
			// Every spot after this one can do even less, and none of them can beat the best one any more.
			if (spot.most <= bestDamage || exact >= MAX_EXACT_PER_TICK) {
				break;
			}

			if (!hasRoom(player.level(), spot.pos)) {
				continue;
			}

			exact++;
			double damage = damage(target, spot.crystal);

			if (damage > bestDamage && damage >= minDamage.get() && isSafe(player, spot.crystal)) {
				best = spot.pos;
				bestDamage = damage;
			}
		}

		if (best == null) {
			return false;
		}

		if (slot != NOT_FOUND && slot != player.getInventory().getSelectedSlot()) {
			hotbar.to(player, slot);
		}

		Vec3 top = Vec3.atBottomCenterOf(best.above());

		if (minecraft.gameMode.useItemOn(player, hand, new BlockHitResult(top, Direction.UP, best, false)).consumesAction()) {
			player.swing(hand);
		}

		return true;
	}

	private int findCrystals(LocalPlayer player) {
		if (player.getMainHandItem().is(Items.END_CRYSTAL)) {
			return player.getInventory().getSelectedSlot();
		}

		for (int slot = 0; switchItem.get() && slot < Inventory.getSelectionSize(); slot++) {
			if (player.getInventory().getItem(slot).is(Items.END_CRYSTAL)) {
				return slot;
			}
		}

		return NOT_FOUND;
	}

	/** Obsidian or bedrock with air above it. */
	private static boolean isCrystalBase(Level level, BlockPos pos) {
		BlockState block = level.getBlockState(pos);
		return (block.is(Blocks.OBSIDIAN) || block.is(Blocks.BEDROCK)) && level.isEmptyBlock(pos.above());
	}

	/** Nothing stands where the crystal would go. Asking the world for that is slower, so it comes second. */
	private static boolean hasRoom(Level level, BlockPos pos) {
		BlockPos above = pos.above();
		return level.getEntities(null, new AABB(above).expandTowards(0, 1, 0)).isEmpty();
	}

	/** Whether you would survive it and stay above the limit. Often clear without the slow calculation. */
	private boolean isSafe(LocalPlayer player, Vec3 crystal) {
		double health = player.getHealth() + player.getAbsorptionAmount();
		double most = mostDamage(player, crystal);

		if (most <= maxSelfDamage.get() && most < health) {
			return true;
		}

		double own = damage(player, crystal);
		return own <= maxSelfDamage.get() && own < health;
	}

	/** What the game takes off before armour counts. */
	private static double damage(LivingEntity entity, Vec3 crystal) {
		return damage(entity, crystal, ServerExplosion.getSeenPercent(crystal, entity));
	}

	/** The damage if nothing were in the way. The real damage is never more than this. */
	private static double mostDamage(LivingEntity entity, Vec3 crystal) {
		return damage(entity, crystal, 1);
	}

	/** @param seen how much of the entity the explosion reaches, from 0 to 1 */
	private static double damage(LivingEntity entity, Vec3 crystal, double seen) {
		double far = Math.sqrt(entity.distanceToSqr(crystal)) / EXPLOSION_REACH;

		if (far > 1) {
			return 0;
		}

		double impact = (1 - far) * seen;
		return (impact * impact + impact) / 2 * 7 * EXPLOSION_REACH + 1;
	}

	/** @param most the damage to the target if nothing were in the way */
	private record Spot(BlockPos pos, Vec3 crystal, double most) {
	}

	@Override
	protected void onDeactivate() {
		pause = 0;
		hotbar.forget();
	}
}
