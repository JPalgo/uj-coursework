package coursework.geometry;

/** Immutable point in the plane. */
public record Point(double x, double y) {

    /** Euclidean distance between two points. */
    public static double euclidean(Point a, Point b) {
        return Math.hypot(a.x() - b.x(), a.y() - b.y());
    }
}
