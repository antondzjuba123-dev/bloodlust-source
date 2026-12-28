package dev.bloodlust.module.combat;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.HotbarSwitch;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.world.BlockPlacer;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/** Puts a cobweb on the feet of your target to slow them down. */
public final class AutoWebModule extends Module {
	public final NumberSetting range = add(new NumberSetting("range", "Range", 4.5, 1, 6, 0.1, " blocks"));
	public final NumberSetting delay = add(new NumberSetting("delay", "Time between webs", 0.5, 0.1, 5, 0.1, " s"));
	public final BooleanSetting onGround = add(new BooleanSetting("on_ground", "Only when they stand on the ground", true));

	private final AutoTargetModule autoTarget;
	private final HotbarSwitch hotbar = new HotbarSwitch();
	private int pause;

	public AutoWebModule(AutoTargetModule autoTarget) {
		super("auto_web", "Auto Web", "Webs your target's feet", Category.COMBAT, Icon.SNAIL);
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
				|| onGround.get() && !target.onGround() || TargetRules.distance(player, target) > range.get()) {
			return;
		}

		BlockPos feet = target.blockPosition();

		// A web on your own feet would slow you down just as much.
		if (!BlockPlacer.isOpen(player.level(), feet) || player.getBoundingBox().intersects(new AABB(feet))
				|| !player.isWithinBlockInteractionRange(feet, 0)) {
			return;
		}

		int slot = BlockPlacer.find(player, stack -> stack.is(Items.COBWEB));

		if (slot != BlockPlacer.NOT_FOUND && BlockPlacer.place(player, feet, hotbar, slot)) {
			pause = (int) Math.round(delay.get() * 20);
		}
	}

	@Override
	protected void onDeactivate() {
		pause = 0;
		hotbar.forget();
	}
}
