package dev.shipstrikes.mixin.common;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.shipstrikes.ShipFrame;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Vanilla shortens a projectile's path to the block it hit before looking for entities on it. For a ship block that
 * point is in plot space, so a crew member standing in front of a bulkhead was never found. Limited to the breath
 * projectiles of Fauna Engine so vanilla and other mods' projectiles keep Sable's behaviour.
 */
@Mixin(ProjectileUtil.class)
abstract class ProjectileUtilMixin {
    @WrapOperation(method = "getHitResult", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/phys/HitResult;getLocation()Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 shipstrikes$worldPathEnd(HitResult hit, Operation<Vec3> original,
                                                 @Local(argsOnly = true) Entity projectile,
                                                 @Local(argsOnly = true) Level level) {
        Vec3 end = original.call(hit);
        return projectile.getClass().getName().startsWith("net.magister.") ? ShipFrame.toWorld(level, end) : end;
    }
}
