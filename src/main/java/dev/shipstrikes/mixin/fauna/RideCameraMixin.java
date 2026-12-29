package dev.shipstrikes.mixin.fauna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.shipstrikes.ShipFrame;
import net.magister.liberanimalium.ride.client.RideCamera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Client side of the target lock: choosing crew as target, and the camera following them. */
@Mixin(value = RideCamera.class, remap = false)
abstract class RideCameraMixin {
    @WrapOperation(method = "pick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getBoundingBox()Lnet/minecraft/world/phys/AABB;"))
    private static AABB shipstrikes$worldCandidate(Entity candidate, Operation<AABB> original) {
        return ShipFrame.worldBounds(candidate, original.call(candidate));
    }

    @WrapOperation(method = "angles", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getPosition(F)Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 shipstrikes$worldFollow(Entity target, float partialTick, Operation<Vec3> original) {
        return ShipFrame.toWorld(target.level(), original.call(target, partialTick));
    }
}
