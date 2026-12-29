package dev.shipstrikes.mixin.fauna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.shipstrikes.ShipFrame;
import net.magister.liberanimalium.attack.entity.AttackProjectileEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Breath projectile: the crew member's own seat or deck must not count as cover. */
@Mixin(value = AttackProjectileEntity.class, remap = false)
abstract class AttackProjectileEntityMixin {
    @WrapOperation(method = "onHitEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private BlockHitResult shipstrikes$ownDeckIsNoCover(Level level, ClipContext ray, Operation<BlockHitResult> original,
                                                        @Local(argsOnly = true) EntityHitResult struck) {
        BlockHitResult hit = original.call(level, ray);
        if (hit.getType() != HitResult.Type.MISS && ShipFrame.shipPose(struck.getEntity()) != null
                && ShipFrame.blockedOnlyAtEnd(level, hit, ray.getTo())) {
            return BlockHitResult.miss(ray.getTo(), hit.getDirection(), hit.getBlockPos());
        }
        return hit;
    }
}
