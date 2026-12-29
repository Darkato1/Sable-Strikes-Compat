package dev.shipstrikes.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

class SwingGeometryTest {
    private static final double EPS = 1.0e-9;

    private static TiltedBox cube(double x, double y, double z, double half) {
        return TiltedBox.upright(x, y, z, half, half, half);
    }

    private static TiltedBox turned(TiltedBox box, Quaterniond turn) {
        return new TiltedBox(box.centre(), turn.transform(box.armX(), new Vector3d()),
                turn.transform(box.armY(), new Vector3d()), turn.transform(box.armZ(), new Vector3d()));
    }

    /** Everything rotated about the world origin, as when attacker and target are on the same turned ship. */
    private static TiltedBox carried(TiltedBox box, Quaterniond turn) {
        TiltedBox tilted = turned(box, turn);
        return new TiltedBox(turn.transform(box.centre(), new Vector3d()), tilted.armX(), tilted.armY(), tilted.armZ());
    }

    /** A flat swing along +Z from the origin, 3 blocks far. */
    private static Swing sweep(double arc) {
        return new Swing(new Vector3d(), new Vector3d(0, 0, 1), 3.0, arc, TiltedBox.upright(0, 0, 1.5, 3, 0.5, 1.5));
    }

    private static boolean hits(Swing swing, TiltedBox body) {
        return swing.reaches(body, body);
    }

    @Test
    void axisAlignedBoxes() {
        assertTrue(cube(0, 0, 0, 1).overlaps(cube(1.9, 1.9, 1.9, 1)));
        assertFalse(cube(0, 0, 0, 1).overlaps(cube(0, 2.1, 0, 1)));
        assertTrue(cube(0, 0, 0, 5).overlaps(cube(1, 1, 1, 0.1)), "one inside the other");
    }

    @Test
    void touchingBoxesDoNotOverlap() {
        assertFalse(cube(0, 0, 0, 1).overlaps(cube(2, 0, 0, 1)));
        assertTrue(cube(0, 0, 0, 1).overlaps(cube(2 - EPS, 0, 0, 1)));
    }

    @Test
    void rotatedBoxReachesFurtherWithItsEdge() {
        Quaterniond eighth = new Quaterniond().rotateY(Math.toRadians(45));
        TiltedBox still = cube(0, 0, 0, 1);
        assertFalse(still.overlaps(cube(2.3, 0, 0, 1)));
        assertTrue(still.overlaps(turned(cube(2.3, 0, 0, 1), eighth)));
        assertFalse(still.overlaps(turned(cube(2.42, 0, 0, 1), eighth)));
        // Near the corner the enclosing boxes intersect, the real shapes do not.
        assertFalse(still.overlaps(turned(cube(2.0, 0, 2.0, 1), eighth)));
    }

    @Test
    void edgesThatPassEachOtherNeedTheCrossProductAxes() {
        // Two long rods, crossing at a distance, with no face of either separating them.
        TiltedBox rodX = turned(TiltedBox.upright(0, 0, 0, 5, 0.5, 0.5), new Quaterniond().rotateX(Math.toRadians(45)));
        TiltedBox rodZ = turned(TiltedBox.upright(0, 1.5, 0, 0.5, 0.5, 5), new Quaterniond().rotateZ(Math.toRadians(45)));
        assertFalse(rodX.overlaps(rodZ), "tips are 0.707 each, 1.5 apart");
        TiltedBox lower = new TiltedBox(new Vector3d(0, 1.4, 0), rodZ.armX(), rodZ.armY(), rodZ.armZ());
        assertTrue(rodX.overlaps(lower));
    }

    @Test
    void overlapIsSymmetricAndUnaffectedByTurningEverything() {
        java.util.Random random = new java.util.Random(7);
        int overlapping = 0;
        for (int i = 0; i < 5000; i++) {
            TiltedBox a = turned(randomBox(random), randomTurn(random));
            TiltedBox b = turned(randomBox(random), randomTurn(random));
            Quaterniond ship = randomTurn(random);
            boolean expected = a.overlaps(b);
            assertEquals(expected, b.overlaps(a));
            assertEquals(expected, carried(a, ship).overlaps(carried(b, ship)));
            // Independent check: a sampled point inside both proves an overlap.
            for (int s = 0; !expected && s < 20; s++) {
                Vector3d p = new Vector3d(a.centre()).fma(random.nextDouble(-1, 1), a.armX())
                        .fma(random.nextDouble(-1, 1), a.armY()).fma(random.nextDouble(-1, 1), a.armZ());
                assertTrue(b.nearestTo(p).distance(p) > EPS);
            }
            overlapping += expected ? 1 : 0;
        }
        assertTrue(overlapping > 500 && overlapping < 4500, "both outcomes were exercised: " + overlapping);
    }

    private static TiltedBox randomBox(java.util.Random random) {
        return TiltedBox.upright(random.nextDouble(-2, 2), random.nextDouble(-2, 2), random.nextDouble(-2, 2),
                random.nextDouble(0.2, 1.5), random.nextDouble(0.2, 1.5), random.nextDouble(0.2, 1.5));
    }

    private static Quaterniond randomTurn(java.util.Random random) {
        return new Quaterniond().rotateXYZ(random.nextDouble(6), random.nextDouble(6), random.nextDouble(6));
    }

    @Test
    void nearestPointAndSpan() {
        assertEquals(new Vector3d(1, 0.5, -1), cube(0, 0, 0, 1).nearestTo(new Vector3d(4, 0.5, -9)));
        assertEquals(new Vector3d(0.2, 0.3, 0.4), cube(0, 0, 0, 1).nearestTo(new Vector3d(0.2, 0.3, 0.4)), "inside");
        TiltedBox diamond = turned(cube(0, 0, 0, 1), new Quaterniond().rotateY(Math.toRadians(45)));
        assertTrue(diamond.nearestTo(new Vector3d(5, 0, 0)).equals(new Vector3d(Math.sqrt(2), 0, 0), EPS));
        assertTrue(diamond.halfSpan().equals(new Vector3d(Math.sqrt(2), 1, Math.sqrt(2)), EPS));
    }

    @Test
    void swingRange() {
        assertTrue(hits(sweep(180), cube(0, 0, 3.4, 0.5)));
        assertFalse(hits(sweep(180), cube(0, 0, 3.51, 0.5)), "just out of range");
        assertFalse(hits(sweep(180), cube(2.9, 0, 2.9, 0.5)), "inside the box, but its corner is beyond the range");
        assertFalse(hits(sweep(180), cube(0, 1.5, 1, 0.5)), "above a flat sweep");
    }

    @Test
    void swingArc() {
        TiltedBox side = cube(2, 0, 0.8, 0.3);
        assertTrue(hits(sweep(180), side));
        assertFalse(hits(sweep(90), side), "outside the swing angle");
        assertTrue(hits(sweep(0), side), "0 means no angle limit");
        assertTrue(hits(sweep(1), cube(0, 0, 0, 0.4)), "standing inside the target");
        assertTrue(hits(sweep(90), TiltedBox.upright(1.5, 0, 1.4, 1, 0.4, 0.1)), "centre outside, nearest point inside");
    }

    @Test
    void swingTurnsWithTheShip() {
        Quaterniond roll = new Quaterniond().rotateZ(Math.toRadians(90));
        Swing level = sweep(180);
        Swing rolled = new Swing(new Vector3d(), roll.transform(new Vector3d(0, 0, 1)), 3, 180, carried(level.volume(), roll));
        TiltedBox overhead = cube(0, 2, 1, 0.4);
        TiltedBox side = cube(2, 0, 1, 0.4);
        assertFalse(hits(level, overhead));
        assertTrue(hits(level, side));
        assertTrue(hits(rolled, overhead), "a flat sweep is upright on a ship lying on its side");
        assertFalse(hits(rolled, side));
    }

    @Test
    void spinReachesBehind() {
        Swing spin = new Swing(new Vector3d(), new Vector3d(0, 0, 1), 3, 360, TiltedBox.upright(0, 0, 0, 3, 0.5, 3));
        assertTrue(hits(spin, cube(0, 0, -3, 0.4)));
    }

    @Test
    void pickMarginWidensTheTargetButNotTheRange() {
        TiltedBox above = cube(0, 1.2, 1, 0.5);
        assertFalse(sweep(180).reaches(above, above));
        assertTrue(sweep(180).reaches(above, cube(0, 1.2, 1, 0.8)));
        assertFalse(sweep(180).reaches(cube(0, 0, 3.6, 0.5), cube(0, 0, 3.6, 0.8)));
    }

    @Test
    void deckAndSeatCarryButWallsDoNot() {
        Vector3d min = new Vector3d(0.2, 64, 0.2);
        Vector3d max = new Vector3d(0.8, 65.95, 0.8);
        assertTrue(Footing.carries(0, 63, 0, min, max), "deck under the feet");
        assertTrue(Footing.carries(1, 63, 0, min, max), "deck beside the feet");
        assertTrue(Footing.carries(0, 64, 0, min, max), "seat in the same cell");
        assertFalse(Footing.carries(1, 64, 0, min, max), "wall beside the legs");
        assertFalse(Footing.carries(1, 65, 0, min, max), "wall beside the head");
        assertFalse(Footing.carries(0, 65, 0, min, max), "block in front of the head");
        Vector3d flushMin = new Vector3d(0.4, 64, 0.2);
        assertFalse(Footing.carries(1, 64, 0, flushMin, new Vector3d(1, 65.95, 0.8)), "wall flush against the body");
        assertTrue(Footing.carries(0, 64, 0, new Vector3d(0.2, 63.9, 0.2), max), "sunk into the seat");
    }
}
