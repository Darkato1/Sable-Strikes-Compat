package dev.shipstrikes.mixin.playabledragons;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.shipstrikes.ShipFrame;
import net.magister.liberanimalium.chassis.FaunaCreature;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.motoko.playabledragons.entity.Possession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Bites made while playing as / steering a Playable Dragons dragon. */
@Mixin(value = Possession.class, remap = false)
abstract class PossessionMixin {
    @WrapOperation(method = {"settleBite", "findBiteTarget", "launch", "serverBite"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;position()Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 shipstrikes$worldPosition(LivingEntity entity, Operation<Vec3> original) {
        return ShipFrame.toWorld(entity, original.call(entity));
    }

    /** Vanilla's check gives up beyond 128 blocks measured in raw (plot) coordinates. */
    @WrapOperation(method = "settleBite", at = @At(value = "INVOKE",
            target = "Lnet/magister/liberanimalium/chassis/FaunaCreature;hasLineOfSight(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean shipstrikes$sight(FaunaCreature dragon, Entity victim, Operation<Boolean> original) {
        return original.call(dragon, victim) || ShipFrame.shipPose(victim) != null && ShipFrame.clearToCrew(
                dragon, dragon.getEyePosition(), ShipFrame.toWorld(victim, victim.getEyePosition()));
    }

    @WrapOperation(method = "settleBite", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"))
    private static void shipstrikes$knockback(LivingEntity victim, double strength, double x, double z,
                                              Operation<Void> original) {
        Vec3 local = ShipFrame.toEntityFrame(victim, new Vec3(x, 0.0, z));
        original.call(victim, strength, local.x, local.z);
    }
}
