package dev.shipstrikes.mixin.common;

import dev.shipstrikes.ShipFrame;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Better Combat sends each hit as a vanilla attack interaction (C2S_AttackRequest.UseVanillaPacket), so the dedicated
 * server's only geometric gate is {@code ServerPlayer#canInteractWithEntity(AABB, double)}.
 *
 * That check compares a plot-space hitbox (AMBUSH crew) with the player's eye. Sable patches it, but only for an eye
 * that is in world space; a player who is itself a plot resident (seated in a ship seat) falls back to the vanilla
 * comparison. This wrap keeps the original verdict and only adds a second, fully world-space test for targets that
 * live in a sub-level plot, so the reach limit stays exactly the vanilla one.
 */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerInteractReachMixin {
    @WrapOperation(method = "handleInteract",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerPlayer;canInteractWithEntity(Lnet/minecraft/world/phys/AABB;D)Z"))
    private boolean shipstrikes$plotResidentReach(ServerPlayer player, AABB hitbox, double slop,
                                                  Operation<Boolean> original) {
        if (original.call(player, hitbox, slop)) {
            return true;
        }
        Level level = player.level();
        SubLevel ship = Sable.HELPER.getContaining(level, (Position) hitbox.getCenter());
        if (ship == null) {
            return false;
        }
        Pose3dc pose = ship.logicalPose();
        Vec3 eyeWorld = Sable.HELPER.projectOutOfSubLevel(level, player.getEyePosition());
        Vec3 eyeInShip = pose.transformPositionInverse(eyeWorld);
        double reach = player.entityInteractionRange() + slop;
        boolean ok = hitbox.distanceToSqr(eyeInShip) < reach * reach;
        ShipFrame.debug("server reach vs plot-resident hitbox: vanilla=false world-space={} (reach {})", ok, reach);
        return ok;
    }
}
