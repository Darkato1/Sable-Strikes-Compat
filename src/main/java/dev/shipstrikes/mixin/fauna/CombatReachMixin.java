package dev.shipstrikes.mixin.fauna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.shipstrikes.ShipFrame;
import net.magister.liberanimalium.chassis.component.melee.CombatReach;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Reach and line-of-sight helpers behind every Fauna Engine bite, Playable Dragons bites and breath projectiles. */
@Mixin(value = CombatReach.class, remap = false)
abstract class CombatReachMixin {
    /** Measured in the crew member's own frame (exact on a tilted ship), returned in world space. */
    @ModifyReturnValue(method = "closestPoint(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;",
            at = @At("RETURN"))
    private static Vec3 shipstrikes$closestPoint(Vec3 nearest, Entity target, Vec3 from) {
        Pose3dc pose = ShipFrame.shipPose(target);
        if (pose == null) {
            return nearest;
        }
        Vec3 origin = ShipFrame.toWorld(target.level(), from);
        return pose.transformPosition(
                CombatReach.closestPoint(target.getBoundingBox(), pose.transformPositionInverse(origin)));
    }

    @WrapOperation(method = "unblocked", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getBoundingBox()Lnet/minecraft/world/phys/AABB;"))
    private static AABB shipstrikes$worldBox(Entity target, Operation<AABB> original) {
        return ShipFrame.worldBounds(target, original.call(target));
    }

    @WrapOperation(method = "unblocked", at = @At(value = "INVOKE",
            target = "Lnet/magister/liberanimalium/chassis/component/melee/CombatReach;lineOfSight(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Z"))
    private static boolean shipstrikes$ownDeckIsNoWall(LivingEntity self, Vec3 from, Vec3 to, Operation<Boolean> original,
                                                       @Local(argsOnly = true) Entity target) {
        return original.call(self, from, to)
                || ShipFrame.shipPose(target) != null && ShipFrame.clearToCrew(self, from, to);
    }
}
