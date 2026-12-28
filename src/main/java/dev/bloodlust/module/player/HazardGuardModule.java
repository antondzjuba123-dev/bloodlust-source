package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.MultiSetting;
import java.util.EnumSet;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Makes dangerous blocks solid for you, so that you bump into them instead of walking in. Sneaking lets you through. */
public final class HazardGuardModule extends Module {
	public final MultiSetting<HazardKind> kinds = add(new MultiSetting<>("kinds", "Keep out of", HazardKind.class,
			EnumSet.of(HazardKind.CACTUS, HazardKind.FIRE, HazardKind.LAVA)));

	public HazardGuardModule() {
		super("hazard_guard", "Hazard Guard", "Keeps you out of danger", Category.PLAYER, Icon.HAZARD);
		alsoKnownAs("AntiCactus", "AntiFire", "AntiWater", "AntiLava");
	}

	/** Fills the whole block at {@code pos} if it is dangerous and the player is not inside it already. */
	public VoxelShape close(VoxelShape original, LocalPlayer player, BlockGetter level, BlockPos pos) {
		if (!isActive() || player.isShiftKeyDown()) {
			return original;
		}

		BlockState block = level.getBlockState(pos);
		boolean dangerous = !block.isAir() && kinds.get().stream().anyMatch(kind -> kind.matches(block));
		return dangerous && !new AABB(pos).intersects(player.getBoundingBox()) ? Shapes.block() : original;
	}
}
