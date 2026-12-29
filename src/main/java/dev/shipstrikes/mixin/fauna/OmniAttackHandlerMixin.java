package dev.shipstrikes.mixin.fauna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.shipstrikes.ShipFrame;
import net.magister.liberanimalium.chassis.component.ranged.OmniAttackHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Breath aimed at the rider's locked target: aim at where the crew member is seen, leading the ship's movement. */
@Mixin(value = OmniAttackHandler.class, remap = false)
abstract class OmniAttackHandlerMixin {
    @WrapOperation(method = "lead", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getBoundingBox()Lnet/minecraft/world/phys/AABB;"))
    private AABB shipstrikes$worldTarget(Entity target, Operation<AABB> original) {
        return ShipFrame.worldBounds(target, original.call(target));
    }

    @WrapOperation(method = "lead", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 shipstrikes$worldDrift(Entity target, Operation<Vec3> original) {
        return ShipFrame.worldMotion(target, original.call(target));
    }
}
