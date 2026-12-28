package dev.bloodlust.module.combat;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.world.BlockPlacer;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.AABB;

/** Boxes in your target with blocks from the hotbar: walls around their body, and a lid on top if you want one. */
public final class AutoTrapModule extends Module {
	public final NumberSetting range = add(new NumberSetting("range", "Range", 4.5, 1, 6, 0.1, " blocks"));
	public final BooleanSetting anyBlock = add(new BooleanSetting("any_block", "Use any full block", true));
	public final NumberSetting delay = add(new NumberSetting("delay", "Time between rounds", 0.1, 0, 2, 0.05, " s"));
	public final NumberSetting perTick = add(new NumberSetting("per_tick", "Blocks at once", 2, 1, 6, 1, ""));
	public final BooleanSetting topCap = add(new BooleanSetting("top_cap", "Close the top", true));

	private final AutoTargetModule autoTarget;
	private final HotbarSwitch hotbar = new HotbarSwitch();
	private int pause;

	public AutoTrapModule(AutoTargetModule autoTarget) {
		super("auto_trap", "Auto Trap", "Boxes in your target", Category.COMBAT, Icon.BOX);
		this.autoTarget = autoTarget;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		if (pause > 0) {
			pause--;
			return;
		}

		LivingEntity target = autoTarget.target();

		if (target == null || Minecraft.getInstance().screen != null || player.isUsingItem()
				|| target instanceof Player other && Bloodlust.people().isFriend(other)
				|| TargetRules.distance(player, target) > range.get()) {
			return;
		}

		int slot = findBlock(player);

		if (slot == BlockPlacer.NOT_FOUND) {
			return;
		}

		int placed = 0;

		for (BlockPos pos : spotsAround(target)) {
			if (placed >= perTick.get().intValue()) {
				break;
			}

			if (canFill(player, target, pos) && BlockPlacer.place(player, pos, hotbar, slot)) {
				placed++;
			}
		}

		if (placed > 0) {
			pause = (int) Math.round(delay.get() * 20);
		}
	}

	/** Obsidian first, because it survives explosions. Other full blocks only if allowed. */
	private int findBlock(LocalPlayer player) {
		int obsidian = BlockPlacer.find(player, stack -> BlockPlacer.isFullBlock(player, stack)
				&& stack.getItem() instanceof BlockItem item && BlockPlacer.isBlastProof(item.getBlock()));

		return obsidian != BlockPlacer.NOT_FOUND || !anyBlock.get() ? obsidian : BlockPlacer.findFullBlock(player);
	}

	/** Bottom walls first, so the upper ones have something to rest on, and the lid last. */
	private List<BlockPos> spotsAround(LivingEntity target) {
		BlockPos feet = target.blockPosition();
		int height = Math.max(1, (int) Math.ceil(target.getBbHeight()));
		List<BlockPos> spots = new ArrayList<>();

		for (int level = 0; level < height; level++) {
			for (Direction side : Direction.Plane.HORIZONTAL) {
				spots.add(feet.above(level).relative(side));
			}
		}

		if (topCap.get()) {
			spots.add(feet.above(height));
		}

		return spots;
	}

	private boolean canFill(LocalPlayer player, LivingEntity target, BlockPos pos) {
		AABB box = new AABB(pos);

		return BlockPlacer.isOpen(player.level(), pos) && player.isWithinBlockInteractionRange(pos, 0)
				&& !target.getBoundingBox().intersects(box) && !player.getBoundingBox().intersects(box);
	}

	@Override
	protected void onDeactivate() {
		pause = 0;
		hotbar.forget();
	}
}
