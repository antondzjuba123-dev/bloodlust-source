package dev.bloodlust.module.world;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Colours the block under the crosshair in the accent colour. */
public final class BlockOverlayModule extends Module {
	/** Keeps the colour from flickering through the block. */
	private static final double LIFT = 0.003;

	public final NumberSetting fill = add(new NumberSetting("fill", "Fill", 20, 0, 80, 5, "%"));
	public final NumberSetting line = add(new NumberSetting("line", "Line", 2, 1, 5, 0.5, ""));

	public BlockOverlayModule() {
		super("block_overlay", "Block Overlay", "Highlights what you aim at", Category.WORLD, Icon.BOX);
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		if (!(Minecraft.getInstance().hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
			return;
		}

		BlockPos pos = hit.getBlockPos();
		VoxelShape shape = player.level().getBlockState(pos).getShape(player.level(), pos);

		if (!shape.isEmpty()) {
			Gizmos.cuboid(shape.bounds().move(pos).inflate(LIFT), GizmoStyle.strokeAndFill(Theme.highlight(),
					line.get().floatValue(), Theme.fade(Theme.accent(0.5F), fill.get().floatValue() / 100)));
		}
	}
}
