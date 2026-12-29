package dev.shipstrikes.bettercombat;

import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.shipstrikes.ShipFrame;
import dev.shipstrikes.geometry.Footing;
import dev.shipstrikes.geometry.Swing;
import dev.shipstrikes.geometry.TiltedBox;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.bettercombat.BetterCombatMod;
import net.bettercombat.client.collision.OrientedBoundingBox;
import net.bettercombat.client.collision.TargetFinder;
import net.bettercombat.logic.TargetHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

/** Finds the ship crew a Better Combat swing reaches, entirely in world space. Client only. */
public final class CrewTargets {
    private static final double SAME_DIRECTION = 1.0e-6;

    private CrewTargets() {
    }

    /**
     * @param chosen   what Better Combat selected; never modified
     * @param cursor   entity under the crosshair, may be null
     * @param swingBox the volume Better Combat used for this swing, in the player's own frame
     * @param range    attack range after all of Better Combat's modifiers
     * @return {@code chosen} itself when no crew has to be added, else a new list with the crew appended
     */
    public static List<Entity> supplement(List<Entity> chosen, Player player, Entity cursor, OrientedBoundingBox swingBox,
                                          double range, double arcDegrees) {
        Vec3 origin = ShipFrame.toWorld(player, TargetFinder.getInitialTracingPoint(player));
        // Sable's entity lookup takes a world box and also searches the plots of the ships inside it.
        AABB search = new AABB(origin, origin).inflate(range + 1.0);
        Set<Entity> crew = new LinkedHashSet<>(player.level().getEntities(player, search,
                entity -> !chosen.contains(entity) && ShipFrame.shipPose(entity) != null
                        && mayBeHit(player, entity, entity == cursor)));
        if (crew.isEmpty()) {
            return chosen;
        }

        Swing swing = worldSwing(player, origin, swingBox, range, arcDegrees);
        crew.removeIf(member -> !isHit(player, member, swing, origin));
        if (crew.isEmpty()) {
            return chosen;
        }
        ShipFrame.debug("swing (range {}, arc {}) also reaches ship crew {}", range, arcDegrees, crew);
        List<Entity> all = new ArrayList<>(chosen);
        all.addAll(crew);
        return all;
    }

    /** Better Combat's rules; an entity under the crosshair may also be neutral. */
    private static boolean mayBeHit(Player player, Entity entity, boolean aimedAt) {
        return entity.isAlive() && !entity.isSpectator() && entity.isPickable() && entity.isAttackable()
                && (entity != player.getVehicle() || TargetHelper.isAttackableMount(entity))
                && TargetHelper.isHitAllowed(aimedAt, TargetHelper.getRelation(player, entity));
    }

    private static Swing worldSwing(Player player, Vec3 origin, OrientedBoundingBox box, double range, double arcDegrees) {
        Quaterniondc turn = viewTurn(player);
        Vector3d centre = JOMLConversion.toJOML(box.center.subtract(TargetFinder.getInitialTracingPoint(player)));
        turn.transform(centre).add(origin.x, origin.y, origin.z);
        TiltedBox volume = new TiltedBox(centre, turned(turn, box.axisX.scale(box.extent.x)),
                turned(turn, box.axisY.scale(box.extent.y)), turned(turn, box.axisZ.scale(box.extent.z)));
        return new Swing(JOMLConversion.toJOML(origin), turned(turn, box.axisZ), range, arcDegrees, volume);
    }

    /**
     * Better Combat builds its box from the bare yaw and pitch. For a rider aboard a ship those are relative to the ship,
     * unless Sable's unlocked camera is on. The look direction Sable reports tells which; when both readings agree the
     * ship wins, because it may still be rolled around the line of sight.
     */
    private static Quaterniondc viewTurn(Player player) {
        Entity vehicle = player.getVehicle();
        Pose3dc ship = vehicle == null ? null : ShipFrame.shipPose(vehicle);
        if (ship == null) {
            return new Quaterniond();
        }
        Vector3dc look = JOMLConversion.toJOML(player.getLookAngle());
        Vec3 bareLook = Vec3.directionFromRotation(player.getXRot(), player.getYRot());
        double offWithShip = look.distanceSquared(turned(ship.orientation(), bareLook));
        double offWithoutShip = look.distanceSquared(JOMLConversion.toJOML(bareLook));
        return offWithShip <= offWithoutShip + SAME_DIRECTION ? ship.orientation() : new Quaterniond();
    }

    private static Vector3dc turned(Quaterniondc turn, Vec3 vector) {
        return turn.transform(JOMLConversion.toJOML(vector));
    }

    private static boolean isHit(Player player, Entity member, Swing swing, Vec3 origin) {
        Pose3dc pose = ShipFrame.shipPose(member);
        AABB hitbox = member.getBoundingBox();
        TiltedBox body = ShipFrame.worldBox(pose, hitbox);
        if (!swing.reaches(body, ShipFrame.worldBox(pose, hitbox.inflate(member.getPickRadius())))) {
            return false;
        }
        return BetterCombatMod.config.allow_attacking_thru_walls
                || isOpen(player, member, origin, JOMLConversion.toMojang(body.nearestTo(swing.origin())))
                || isOpen(player, member, origin, JOMLConversion.toMojang(body.centre()));
    }

    /**
     * Stricter than {@link ShipFrame#clearToCrew}: a wall can be flush against a crew member, so being close to the end
     * of the ray is not enough. The block must carry them, and not be a floor that is struck from underneath.
     */
    private static boolean isOpen(Player player, Entity member, Vec3 from, Vec3 to) {
        BlockHitResult hit = ShipFrame.firstBlock(player, from, to);
        if (hit.getType() == HitResult.Type.MISS) {
            return true;
        }
        BlockPos block = hit.getBlockPos();
        AABB body = member.getBoundingBox();
        return hit.getDirection() != Direction.DOWN
                && ShipFrame.blockedOnlyAtEnd(player.level(), hit, to)
                && ShipFrame.isOnShipOf(member, block)
                && Footing.carries(block.getX(), block.getY(), block.getZ(),
                        new Vector3d(body.minX, body.minY, body.minZ), new Vector3d(body.maxX, body.maxY, body.maxZ));
    }
}
