package dev.shipstrikes.mixin.saintsdragons;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.shipstrikes.ShipFrame;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Saint's Dragons has no shared hit-test: each ability, breath stream and projectile does its own maths on the target.
 * So this one mixin covers all of its attack classes and swaps, at the call site, each coordinate read from a
 * {@code LivingEntity} for its world-space value, each ship-block impact point likewise, and each push into the
 * target's own frame. Calls the dragon makes on itself are compiled against its own class and never match; for
 * anything that is not on a ship the wrappers return the original value.
 *
 * {@code require = 0}: no single class contains all of these calls.
 */
@Pseudo
@Mixin(targets = {
        "com.leon.saintsdragons.server.ai.dragonbrain.DragonNearbyEntities",
        "com.leon.saintsdragons.server.entity.ability.DragonAimHelper",
        "com.leon.saintsdragons.server.entity.ability.DragonCombatAim",
        "com.leon.saintsdragons.server.entity.ability.DragonMeleeGeometry",
        "com.leon.saintsdragons.server.entity.ability.abilities.atroxiia.AtroxiiaDevastatingSweepAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.atroxiia.AtroxiiaFrostImpact",
        "com.leon.saintsdragons.server.entity.ability.abilities.atroxiia.AtroxiiaHelheimQuakeAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.atroxiia.AtroxiiaPreciseStrikeAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.atroxiia.AtroxiiaSlamAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.atroxiia.AtroxiiaSlitherAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.atroxiia.AtroxiiaSwipeAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.atroxiia.AtroxiiaUnderwaterBiteAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.cindervane.CindervaneBiteAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.cindervane.CindervaneFireBodyAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.cindervane.CindervaneSlashGrabAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.ignivorus.IgnivorusBiteAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.ignivorus.IgnivorusBodySlamAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.ignivorus.IgnivorusFireBreathAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.ignivorus.IgnivorusFireballAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.ignivorus.IgnivorusStompAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.ignivorus.IgnivorusWingSwipeAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.nulljaw.NulljawBiteAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.raevyx.RaevyxBeamAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.raevyx.RaevyxChainLightningAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.raevyx.RaevyxDiveImpactAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.raevyx.RaevyxGroundRendAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.raevyx.RaevyxHornGoreAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.raevyx.RaevyxRoarAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.stegonaut.StegonautBiteAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.stegonaut.StegonautChinSlamAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.stegonaut.StegonautGroundEatingAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.stegonaut.StegonautGroundSlamAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.varasuchus.VarasuchusBite2Ability",
        "com.leon.saintsdragons.server.entity.ability.abilities.varasuchus.VarasuchusBiteAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.varasuchus.VarasuchusHornGoreAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.varasuchus.VarasuchusSlashBarrageAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.varasuchus.VarasuchusTailAttackAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.varasuchus.VarasuchusTailguardAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.volitans.VolitansBiteAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.volitans.VolitansHornGoreAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.volitans.VolitansRoarAbility",
        "com.leon.saintsdragons.server.entity.ability.abilities.volitans.VolitansUltimateAbility",
        "com.leon.saintsdragons.server.entity.component.SweptBreathStream",
        "com.leon.saintsdragons.server.entity.component.VolitansBreathCombatComponent",
        "com.leon.saintsdragons.server.entity.component.VolitansBreathStream",
        "com.leon.saintsdragons.server.entity.dragons.cindervane.Cindervane",
        "com.leon.saintsdragons.server.entity.dragons.ignivorus.Ignivorus",
        "com.leon.saintsdragons.server.entity.dragons.raevyx.Raevyx",
        "com.leon.saintsdragons.server.entity.dragons.varasuchus.Varasuchus",
        "com.leon.saintsdragons.server.entity.effect.GroundFissureEntity",
        "com.leon.saintsdragons.server.entity.effect.cindervane.CindervaneFireballEntity",
        "com.leon.saintsdragons.server.entity.effect.ignivorus.IgnivorusFireballEntity",
        "com.leon.saintsdragons.server.entity.effect.ignivorus.IgnivorusFlameEntity",
        "com.leon.saintsdragons.server.entity.effect.ignivorus.IgnivorusMagmaPillarEntity",
        "com.leon.saintsdragons.server.entity.effect.ignivorus.IgnivorusSkyfallEntity",
        "com.leon.saintsdragons.server.entity.effect.raevyx.RaevyxLightningChainEntity",
        "com.leon.saintsdragons.server.entity.effect.stegonaut.StegonautAmethystPillarEntity",
        "com.leon.saintsdragons.server.entity.effect.stegonaut.StegonautGroundChunkEntity",
        "com.leon.saintsdragons.server.entity.effect.volitans.VolitansPoisonOrbEntity",
        "com.leon.saintsdragons.server.entity.effect.volitans.VolitansWaterBreathEntity"
}, remap = false)
abstract class DragonAttackMixin {
    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getBoundingBox()Lnet/minecraft/world/phys/AABB;"))
    private static AABB shipstrikes$box(LivingEntity target, Operation<AABB> original) {
        return ShipFrame.worldBounds(target, original.call(target));
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;position()Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 shipstrikes$position(LivingEntity target, Operation<Vec3> original) {
        return ShipFrame.toWorld(target, original.call(target));
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getEyePosition()Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 shipstrikes$eye(LivingEntity target, Operation<Vec3> original) {
        return ShipFrame.toWorld(target, original.call(target));
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getX()D"))
    private static double shipstrikes$x(LivingEntity target, Operation<Double> original) {
        return ShipFrame.shipPose(target) == null ? original.call(target) : ShipFrame.toWorld(target, target.position()).x;
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getY()D"))
    private static double shipstrikes$y(LivingEntity target, Operation<Double> original) {
        return ShipFrame.shipPose(target) == null ? original.call(target) : ShipFrame.toWorld(target, target.position()).y;
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getZ()D"))
    private static double shipstrikes$z(LivingEntity target, Operation<Double> original) {
        return ShipFrame.shipPose(target) == null ? original.call(target) : ShipFrame.toWorld(target, target.position()).z;
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;push(DDD)V"))
    private static void shipstrikes$push(LivingEntity target, double x, double y, double z, Operation<Void> original) {
        Vec3 local = ShipFrame.toEntityFrame(target, new Vec3(x, y, z));
        original.call(target, local.x, local.y, local.z);
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"))
    private static void shipstrikes$knockback(LivingEntity target, double strength, double x, double z,
                                              Operation<Void> original) {
        Vec3 local = ShipFrame.toEntityFrame(target, new Vec3(x, 0.0, z));
        original.call(target, strength, local.x, local.z);
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private static void shipstrikes$motion(LivingEntity target, Vec3 motion, Operation<Void> original) {
        original.call(target, ShipFrame.toEntityFrame(target, motion));
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private static BlockHitResult shipstrikes$clip(Level level, ClipContext ray, Operation<BlockHitResult> original) {
        return ShipFrame.worldHit(level, original.call(level, ray));
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private static BlockHitResult shipstrikes$serverClip(ServerLevel level, ClipContext ray, Operation<BlockHitResult> original) {
        return ShipFrame.worldHit(level, original.call(level, ray));
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/phys/EntityHitResult;getLocation()Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 shipstrikes$entityHit(EntityHitResult hit, Operation<Vec3> original) {
        return ShipFrame.toWorld(hit.getEntity().level(), original.call(hit));
    }
}
