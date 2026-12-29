package dev.shipstrikes.mixin.fauna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.shipstrikes.ShipFrame;
import net.magister.liberanimalium.chassis.component.melee.OmniMeleeAttackHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Bite: choose the biting head by the target's visible position and knock it back in the right direction. */
@Mixin(value = OmniMeleeAttackHandler.class, remap = false)
abstract class OmniMeleeAttackHandlerMixin {
    @WrapOperation(method = "dealHit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;position()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 shipstrikes$worldPosition(LivingEntity entity, Operation<Vec3> original) {
        return ShipFrame.toWorld(entity, original.call(entity));
    }

    @WrapOperation(method = "dealHit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"))
    private void shipstrikes$knockback(LivingEntity target, double strength, double x, double z, Operation<Void> original) {
        Vec3 local = ShipFrame.toEntityFrame(target, new Vec3(x, 0.0, z));
        original.call(target, strength, local.x, local.z);
    }
}
