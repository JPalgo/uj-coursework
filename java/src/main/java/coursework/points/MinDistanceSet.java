package coursework.points;

import coursework.geometry.Point;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A collection of points in which no two points may be closer than a configurable minimum distance,
 * under a configurable distance measure (Euclidean by default, minimum 1.0).
 *
 * <p>Adding a point that is too close to an existing one is rejected. Changing the measure or the minimum
 * re-validates the whole set: every point involved in a violation is evicted and reported in the exception.
 */
public final class MinDistanceSet {

    private final List<Point> points = new ArrayList<>();
    private DistanceMeasure measure = Point::euclidean;
    private double minDistance = 1.0;

    public void setDistanceMeasure(DistanceMeasure newMeasure) throws TooCloseException {
        this.measure = java.util.Objects.requireNonNull(newMeasure);
        evictViolators();
    }

    public void setMinDistanceAllowed(double newMinDistance) throws TooCloseException {
        if (newMinDistance < 0 || Double.isNaN(newMinDistance)) {
            throw new IllegalArgumentException("minimum distance must be >= 0");
        }
        this.minDistance = newMinDistance;
        evictViolators();
    }

    /** Adds {@code point} unless it is closer than the minimum to an existing point. */
    public void addPoint(Point point) throws TooCloseException {
        List<Point> conflicts = new ArrayList<>();
        for (Point existing : points) {
            if (measure.distance(point, existing) < minDistance) {
                conflicts.add(existing);
            }
        }
        if (!conflicts.isEmpty()) {
            List<Point> reported = new ArrayList<>();
            reported.add(point);
            reported.addAll(conflicts);
            throw new TooCloseException(reported);
        }
        points.add(point);
    }

    /** Snapshot of the stored points in insertion order. */
    public List<Point> getPoints() {
        return List.copyOf(points);
    }

    /** Points ordered by increasing distance from {@code reference} (stable for equal distances). */
    public List<Point> getSortedPoints(Point reference) {
        List<Point> sorted = new ArrayList<>(points);
        sorted.sort(Comparator.comparingDouble(p -> measure.distance(p, reference)));
        return sorted;
    }

    private void evictViolators() throws TooCloseException {
        Set<Point> violators = new LinkedHashSet<>();
        for (int i = 0; i < points.size(); i++) {
            for (int j = i + 1; j < points.size(); j++) {
                if (measure.distance(points.get(i), points.get(j)) < minDistance) {
                    violators.add(points.get(i));
                    violators.add(points.get(j));
                }
            }
        }
        if (!violators.isEmpty()) {
            points.removeAll(violators);
            throw new TooCloseException(new ArrayList<>(violators));
        }
    }
}
