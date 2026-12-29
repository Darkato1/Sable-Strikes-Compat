package dev.shipstrikes.geometry;

import org.joml.Vector3d;
import org.joml.Vector3dc;

/**
 * A box at any orientation: a centre plus three mutually perpendicular arms, each reaching from the centre to the
 * middle of a face. Uses JOML only, so it can be tested without the game.
 */
public record TiltedBox(Vector3dc centre, Vector3dc armX, Vector3dc armY, Vector3dc armZ) {
    /** Squared sine below which two arms count as parallel; their cross product is then no usable direction. */
    private static final double PARALLEL = 1.0e-12;

    public static TiltedBox upright(double centreX, double centreY, double centreZ, double halfX, double halfY, double halfZ) {
        return new TiltedBox(new Vector3d(centreX, centreY, centreZ), new Vector3d(halfX, 0.0, 0.0),
                new Vector3d(0.0, halfY, 0.0), new Vector3d(0.0, 0.0, halfZ));
    }

    /** Half the size of the smallest axis-aligned box around this one. */
    public Vector3d halfSpan() {
        return armX.absolute(new Vector3d()).add(armY.absolute(new Vector3d())).add(armZ.absolute(new Vector3d()));
    }

    /** Exact overlap test. Boxes that only share a face, edge or corner do not overlap. */
    public boolean overlaps(TiltedBox other) {
        Vector3d gap = other.centre.sub(centre, new Vector3d());
        Vector3dc[] mine = arms();
        Vector3dc[] theirs = other.arms();
        for (int i = 0; i < 3; i++) {
            if (apartAlong(mine[i], gap, other) || apartAlong(theirs[i], gap, other)) {
                return false;
            }
        }
        Vector3d edgePair = new Vector3d();
        for (Vector3dc a : mine) {
            for (Vector3dc b : theirs) {
                a.cross(b, edgePair);
                if (edgePair.lengthSquared() > PARALLEL * a.lengthSquared() * b.lengthSquared()
                        && apartAlong(edgePair, gap, other)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** The point of this solid box closest to {@code from}; {@code from} itself when it lies inside. */
    public Vector3d nearestTo(Vector3dc from) {
        Vector3d offset = from.sub(centre, new Vector3d());
        Vector3d nearest = new Vector3d(centre);
        for (Vector3dc arm : arms()) {
            double lengthSquared = arm.lengthSquared();
            if (lengthSquared > 0.0) {
                nearest.fma(Math.clamp(offset.dot(arm) / lengthSquared, -1.0, 1.0), arm);
            }
        }
        return nearest;
    }

    private boolean apartAlong(Vector3dc direction, Vector3dc gap, TiltedBox other) {
        return direction.lengthSquared() > 0.0
                && Math.abs(gap.dot(direction)) >= shadow(direction) + other.shadow(direction);
    }

    /** Half the length of this box's projection on {@code direction}, scaled by that vector's length. */
    private double shadow(Vector3dc direction) {
        return Math.abs(armX.dot(direction)) + Math.abs(armY.dot(direction)) + Math.abs(armZ.dot(direction));
    }

    private Vector3dc[] arms() {
        return new Vector3dc[] {armX, armY, armZ};
    }
}
