package dev.bloodlust.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.bloodlust.Bloodlust;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** This class is only used for movement, so line of sight and block picking still pass through water. */
@Mixin(BlockCollisions.class)
abstract class BlockCollisionsMixin {
	@Shadow
	@Final
	private CollisionContext context;

	@Shadow
	@Final
	private CollisionGetter collisionGetter;

	@Shadow
	@Final
	private BlockPos.MutableBlockPos pos;

	@ModifyExpressionValue(
			method = "computeNext",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/shapes/CollisionContext;getCollisionShape(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/CollisionGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
	private VoxelShape bloodlust$changeShape(VoxelShape shape) {
		if (!(context instanceof EntityCollisionContext entityContext)
				|| !(entityContext.getEntity() instanceof LocalPlayer player)) {
			return shape;
		}

		VoxelShape withSurface = Bloodlust.modules().jesus.addSurface(shape, player, collisionGetter, pos);
		return Bloodlust.modules().hazardGuard.close(withSurface, player, collisionGetter, pos);
	}
}
