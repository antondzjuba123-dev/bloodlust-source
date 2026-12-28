package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

/** Lets you open chests and use blocks through mobs and other things that stand in front of them. */
public final class GhostHandModule extends Module {
	private static @Nullable GhostHandModule instance;

	public final BooleanSetting onlyContainers = add(new BooleanSetting("only_containers", "Only chests and similar",
			true));
	public final BooleanSetting keepAttacks = add(new BooleanSetting("keep_attacks", "Still hit mobs while attacking",
			true));

	public GhostHandModule() {
		super("ghost_hand", "Ghost Hand", "Use blocks through mobs", Category.WORLD, Icon.GHOST);
		alsoKnownAs("NoEntityTrace", "ThroughEntities");
		instance = this;
	}

	/**
	 * What the player is aiming at. Called by the game every frame, from {@code GhostHandMixin}, with what it found. If that
	 * is a mob and there is a block you can use right behind it, the block is returned instead.
	 */
	public static HitResult aimedAt(LocalPlayer player, HitResult found, float partialTick, Entity viewer) {
		GhostHandModule module = instance;

		if (module == null || !module.isActive() || !(found instanceof EntityHitResult)) {
			return found;
		}

		Minecraft minecraft = Minecraft.getInstance();

		if (module.keepAttacks.get() && minecraft.options.keyAttack.isDown()) {
			return found;
		}

		HitResult behind = viewer.pick(player.blockInteractionRange(), partialTick, false);

		if (behind instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK
				&& (!module.onlyContainers.get() || isUsable(player, block.getBlockPos()))) {
			return behind;
		}

		return found;
	}

	/** A chest, a furnace, a crafting table and everything else that opens a screen. */
	private static boolean isUsable(LocalPlayer player, BlockPos pos) {
		BlockState state = player.level().getBlockState(pos);
		return state.hasBlockEntity() || state.getMenuProvider(player.level(), pos) != null;
	}
}
