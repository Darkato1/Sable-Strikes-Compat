package dev.shipstrikes.geometry;

import org.joml.Vector3dc;

/** Tells the deck or seat that carries a crew member from a wall next to them. All values are in the ship's frame. */
public final class Footing {
    /** A sitting body sinks a little into what carries it. */
    private static final double SINK = 0.5;
    private static final double SKIN = 0.01;

    private Footing() {
    }

    /** Whether block cell (x, y, z) is at foot level or below, or is the cell the lower body itself sits in. */
    public static boolean carries(int x, int y, int z, Vector3dc bodyMin, Vector3dc bodyMax) {
        if (y + 1 <= bodyMin.y() + SINK) {
            return true;
        }
        return y < (bodyMin.y() + bodyMax.y()) / 2.0
                && x < bodyMax.x() - SKIN && x + 1 > bodyMin.x() + SKIN
                && z < bodyMax.z() - SKIN && z + 1 > bodyMin.z() + SKIN;
    }
}
