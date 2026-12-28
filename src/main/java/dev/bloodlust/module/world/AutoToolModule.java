package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.ItemStats;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Takes out the fastest hotbar tool for the block you mine. A tool that makes the block drop always goes first. */
public final class AutoToolModule extends Module {
	private static final double DROPS_BONUS = 1000;

	public final BooleanSetting switchBack = add(new BooleanSetting("switch_back", "Switch back after", true));
	public final BooleanSetting spareWornOut = add(new BooleanSetting("spare_worn_out", "Spare worn-out tools", true));

	private final VeinMinerModule veinMiner;
	private final HotbarSwitch hotbar = new HotbarSwitch();

	public AutoToolModule(VeinMinerModule veinMiner) {
		super("auto_tool", "Auto Tool", "Picks the right tool", Category.WORLD, Icon.PICKAXE);
		this.veinMiner = veinMiner;
	}

	/** Called right before the game mines a block. Returns true if it changed the held item. */
	public boolean prepare(LocalPlayer player, BlockPos pos) {
		if (!isActive() || player.hasInfiniteMaterials()) {
			return false;
		}

		BlockState block = player.level().getBlockState(pos);

		if (block.isAir()) {
			return false;
		}

		Inventory inventory = player.getInventory();
		int best = inventory.getSelectedSlot();
		double bestScore = score(inventory.getItem(best), block);

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			double score = score(inventory.getItem(slot), block);

			if (score > bestScore) {
				best = slot;
				bestScore = score;
			}
		}

		if (best == inventory.getSelectedSlot()) {
			return false;
		}

		hotbar.to(player, best);
		return true;
	}

	private double score(ItemStack stack, BlockState block) {
		if (spareWornOut.get() && ItemStats.isWornOut(stack)) {
			return 0;
		}

		double speed = stack.getDestroySpeed(block);

		if (speed > 1) {
			speed += ItemStats.bonus(stack, Attributes.MINING_EFFICIENCY);
		}

		boolean drops = !block.requiresCorrectToolForDrops() || stack.isCorrectToolForDrops(block);
		return drops ? speed + DROPS_BONUS : speed;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.gameMode == null || minecraft.gameMode.isDestroying() || minecraft.options.keyAttack.isDown()
				|| veinMiner.isBusy()) {
			return;
		}

		if (switchBack.get()) {
			hotbar.back(player);
		} else {
			hotbar.forget();
		}
	}

	@Override
	protected void onDeactivate() {
		hotbar.forget();
	}
}
