package dev.shipstrikes;

import com.mojang.logging.LogUtils;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.LevelPoseProviderExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.shipstrikes.geometry.TiltedBox;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.slf4j.Logger;

/**
 * Converts between the world and the plot a Sable ship is stored in. Everything here leaves ordinary entities and
 * points untouched.
 */
public final class ShipFrame {
    public static final boolean DEBUG = Boolean.getBoolean("shipstrikes.debug");

    private static final Logger LOGGER = LogUtils.getLogger();
    /** How close to its end a blocked ray may stop and still have met only what the target stands or sits on. */
    private static final double END_TOLERANCE = 0.75;

    private ShipFrame() {
    }

    /** Pose of the ship whose plot holds the entity, or null for an entity in the world. */
    public static Pose3dc shipPose(Entity entity) {
        SubLevel ship = Sable.HELPER.getContaining(entity);
        return ship == null ? null : currentPose(entity.level(), ship);
    }

    /** A client level may be using a different pose than the ship's last ticked one, e.g. while picking for a frame. */
    private static Pose3dc currentPose(Level level, SubLevel ship) {
        return level instanceof LevelPoseProviderExtension poses ? poses.sable$getPose(ship) : ship.logicalPose();
    }

    public static Vec3 toWorld(Level level, Vec3 point) {
        SubLevel ship = Sable.HELPER.getContaining(level, point.x, point.z);
        return ship == null ? point : currentPose(level, ship).transformPosition(point);
    }

    /** {@code point} is in the entity's own frame. It may lie outside the plot, so the entity decides the ship. */
    public static Vec3 toWorld(Entity entity, Vec3 point) {
        Pose3dc pose = shipPose(entity);
        return pose == null ? point : pose.transformPosition(point);
    }

    /** World axis-aligned bounds around {@code box}, which is in the entity's own frame. */
    public static AABB worldBounds(Entity entity, AABB box) {
        Pose3dc pose = shipPose(entity);
        if (pose == null) {
            return box;
        }
        TiltedBox tilted = worldBox(pose, box);
        Vector3dc centre = tilted.centre();
        Vector3d half = tilted.halfSpan();
        return new AABB(centre.x() - half.x, centre.y() - half.y, centre.z() - half.z,
                centre.x() + half.x, centre.y() + half.y, centre.z() + half.z);
    }

    /** The exact world shape of a box stored in the frame of {@code pose}. */
    public static TiltedBox worldBox(Pose3dc pose, AABB box) {
        return new TiltedBox(
                pose.transformPosition(JOMLConversion.toJOML(box.getCenter())),
                pose.transformNormal(new Vector3d(box.getXsize() / 2.0, 0.0, 0.0)),
                pose.transformNormal(new Vector3d(0.0, box.getYsize() / 2.0, 0.0)),
                pose.transformNormal(new Vector3d(0.0, 0.0, box.getZsize() / 2.0)));
    }

    /**
     * World movement per tick of an entity whose own {@code motion} is {@code motion}: a crew member's motion is
     * relative to the ship, so the distance the ship carried them since its last tick is added.
     */
    public static Vec3 worldMotion(Entity entity, Vec3 motion) {
        SubLevel ship = Sable.HELPER.getContaining(entity);
        if (ship == null) {
            return motion;
        }
        Vec3 place = entity.position();
        Vec3 carried = ship.logicalPose().transformPosition(place).subtract(ship.lastPose().transformPosition(place));
        return ship.logicalPose().transformNormal(motion).add(carried);
    }

    /** Turns a world direction or push into the frame the entity moves in. */
    public static Vec3 toEntityFrame(Entity entity, Vec3 direction) {
        Pose3dc pose = shipPose(entity);
        return pose == null ? direction : pose.transformNormalInverse(direction);
    }

    /** The same hit with only its location moved to world space; the block position still names the ship's block. */
    public static BlockHitResult worldHit(Level level, BlockHitResult hit) {
        Vec3 location = toWorld(level, hit.getLocation());
        if (location == hit.getLocation()) {
            return hit;
        }
        return hit.getType() == HitResult.Type.MISS
                ? BlockHitResult.miss(location, hit.getDirection(), hit.getBlockPos())
                : new BlockHitResult(location, hit.getDirection(), hit.getBlockPos(), hit.isInside());
    }

    /** Whether the ray got so close to {@code end} that it met the target's own deck or seat rather than a wall. */
    public static boolean blockedOnlyAtEnd(Level level, HitResult hit, Vec3 end) {
        return toWorld(level, hit.getLocation()).closerThan(toWorld(level, end), END_TOLERANCE);
    }

    /** Whether a collider ray is free, or stopped only by what the crew member at its end stands or sits on. */
    public static boolean clearToCrew(Entity viewer, Vec3 from, Vec3 to) {
        BlockHitResult hit = firstBlock(viewer, from, to);
        return hit.getType() == HitResult.Type.MISS || blockedOnlyAtEnd(viewer.level(), hit, to);
    }

    public static BlockHitResult firstBlock(Entity viewer, Vec3 from, Vec3 to) {
        return viewer.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, viewer));
    }

    /** Whether a block belongs to the ship whose plot holds the entity. */
    public static boolean isOnShipOf(Entity crew, BlockPos block) {
        SubLevel ship = Sable.HELPER.getContaining(crew);
        return ship != null && ship == Sable.HELPER.getContaining(crew.level(), block);
    }

    public static void debug(String message, Object... values) {
        if (DEBUG) {
            LOGGER.info("[Ship Strikes] " + message, values);
        }
    }
}
