package dev.shipstrikes.geometry;

import org.joml.Vector3d;
import org.joml.Vector3dc;

/**
 * One melee swing in world space.
 *
 * @param origin     where the weapon starts, at the attacker's shoulder
 * @param forward    direction the attacker looks in
 * @param range      longest distance from the origin that can be hit
 * @param arcDegrees full opening angle of the swing; 0 means the angle is not limited
 * @param volume     box the weapon passes through
 */
public record Swing(Vector3dc origin, Vector3dc forward, double range, double arcDegrees, TiltedBox volume) {
    /**
     * @param body   the target's hitbox, which decides distance and angle
     * @param target the hitbox including any extra margin that makes the target easier to hit
     */
    public boolean reaches(TiltedBox body, TiltedBox target) {
        Vector3d nearest = body.nearestTo(origin);
        return nearest.distanceSquared(origin) <= range * range
                && (withinArc(nearest) || withinArc(body.centre()))
                && volume.overlaps(target);
    }

    private boolean withinArc(Vector3dc point) {
        if (arcDegrees <= 0.0 || arcDegrees >= 360.0) {
            return true;
        }
        Vector3d toPoint = point.sub(origin, new Vector3d());
        // atan2 yields 0 for a target around the origin, which therefore counts as straight ahead.
        double angle = Math.atan2(forward.cross(toPoint, new Vector3d()).length(), forward.dot(toPoint));
        return Math.toDegrees(angle) <= arcDegrees / 2.0;
    }
}
