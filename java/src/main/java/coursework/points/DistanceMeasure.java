package coursework.points;

import coursework.geometry.Point;

/** A (pluggable) distance function between two points. */
@FunctionalInterface
public interface DistanceMeasure {
    double distance(Point a, Point b);
}
