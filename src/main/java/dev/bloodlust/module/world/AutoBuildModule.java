package dev.bloodlust.module.world;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.WorldShapes;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.NumberSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Builds a simple shape where you look, out of full blocks in your hotbar. It shows what is left to build, waits for you
 * to come closer, and switches itself off when it is done.
 */
public final class AutoBuildModule extends Module {
	private static final int PATIENCE_TICKS = 200;
	/** The module may have been left on when the game was closed, which is no reason to build something right away. */
	private static final int TICKS_AFTER_JOINING = 20;
	private static final float LINE_WIDTH = 1.5F;

	public final ModeSetting<BuildShape> shape = add(new ModeSetting<>("shape", "Build", BuildShape.WALL));
	public final NumberSetting width = add(new NumberSetting("width", "Width", 5, 1, 15, 1, " blocks"));
	public final NumberSetting height = add(new NumberSetting("height", "Height or length", 3, 1, 15, 1, " blocks"));

	private final HotbarSwitch hotbar = new HotbarSwitch();
	private final List<BlockPos> plan = new ArrayList<>();
	private int waited;
	private final WorldShapes shapes = new WorldShapes();
	/** Whether the plan changed since its boxes were put together. */
	private boolean outdated;
	private int builtColor;

	public AutoBuildModule() {
		super("auto_build", "Auto Build", "Builds simple shapes", Category.WORLD, Icon.BUILDING);
		width.showWhen(() -> shape.get() != BuildShape.SHELTER && shape.get() != BuildShape.PILLAR);
		height.showWhen(() -> shape.get() != BuildShape.SHELTER);
	}

	@Override
	protected void onActivate(LocalPlayer player) {
		if (player.tickCount < TICKS_AFTER_JOINING) {
			setEnabled(false);
			return;
		}

		BlockPos start = Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
				? BuildAssistModule.spotFor(player, hit)
				: player.blockPosition().relative(player.getDirection(), 2);
		plan.addAll(shape.get().plan(start, player.getDirection(), player.blockPosition(), width.get().intValue(),
				height.get().intValue()));
		outdated = true;
	}

	@Override
	protected void onTick(LocalPlayer player) {
		outdated |= plan.removeIf(pos -> !BlockPlacer.isOpen(player.level(), pos));

		if (plan.isEmpty()) {
			finish("Auto Build is done", "Everything is in place");
			return;
		}

		if (Minecraft.getInstance().screen != null || player.isUsingItem()) {
			return;
		}

		int slot = BlockPlacer.findFullBlock(player);

		if (slot == BlockPlacer.NOT_FOUND) {
			finish("Auto Build stopped", "There are no full blocks in your hotbar");
			return;
		}

		for (BlockPos pos : plan) {
			if (player.isWithinBlockInteractionRange(pos, 0) && BlockPlacer.place(player, pos, hotbar, slot)) {
				waited = 0;
				return;
			}
		}

		if (waited++ >= PATIENCE_TICKS) {
			finish("Auto Build stopped", "The rest was out of reach");
		}
	}

	private void finish(String title, String detail) {
		setEnabled(false);
		Bloodlust.toasts().tell(icon(), title, detail);
	}

	@Override
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
		int color = Theme.highlight();

		if (outdated || color != builtColor) {
			outdated = false;
			builtColor = color;
			shapes.clear();
			GizmoStyle style = GizmoStyle.stroke(color, LINE_WIDTH);

			for (BlockPos pos : plan) {
				AABB box = new AABB(pos);
				shapes.group(box);
				shapes.box(box, style);
			}
		}

		shapes.draw(camera, false);
	}

	@Override
	protected void onDeactivate() {
		plan.clear();
		outdated = true;
		waited = 0;
		hotbar.forget();
	}
}
