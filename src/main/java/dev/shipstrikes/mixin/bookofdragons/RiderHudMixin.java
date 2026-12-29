package dev.shipstrikes.mixin.bookofdragons;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.shipstrikes.ShipFrame;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The brackets drawn around the locked target. */
@Mixin(targets = "net.magister.bookofdragons.client.gui.hud.RiderHud", remap = false)
abstract class RiderHudMixin {
    @WrapOperation(method = "renderLock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getPosition(F)Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 shipstrikes$worldMarker(Entity target, float partialTick, Operation<Vec3> original) {
        return ShipFrame.toWorld(target.level(), original.call(target, partialTick));
    }
}
