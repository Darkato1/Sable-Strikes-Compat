package dev.shipstrikes.mixin.fauna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.shipstrikes.ShipFrame;
import net.magister.liberanimalium.ride.RideModule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A ridden dragon turns its head towards the locked or guarded-against target. */
@Mixin(value = RideModule.class, remap = false)
abstract class RideModuleMixin {
    @WrapOperation(method = "riderView", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getBoundingBox()Lnet/minecraft/world/phys/AABB;"))
    private static AABB shipstrikes$worldFocus(Entity focus, Operation<AABB> original) {
        return ShipFrame.worldBounds(focus, original.call(focus));
    }
}
