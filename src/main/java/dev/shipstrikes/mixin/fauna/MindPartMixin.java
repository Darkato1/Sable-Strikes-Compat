package dev.shipstrikes.mixin.fauna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.shipstrikes.ShipFrame;
import net.magister.liberanimalium.body.mind.MindPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Sight check gating Book of Dragons' Lightning Strike ability. */
@Mixin(value = MindPart.class, remap = false)
abstract class MindPartMixin {
    @WrapOperation(method = "sees", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getEyePosition()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 shipstrikes$worldEye(Entity other, Operation<Vec3> original) {
        return ShipFrame.toWorld(other, original.call(other));
    }
}
