package coursework.geometry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Collects points, finds the closest pair with {@link ClosestPair#parallel} and then hands out every point
 * except the two members of that pair, in their original order.
 */
public final class Eliminator implements PointEliminator {

    private final List<Point> points = new ArrayList<>();
    private BiFunction<Point, Point, Double> distance = Point::euclidean;
    private int threads = Runtime.getRuntime().availableProcessors();
    private PointPair closest;
    private int nextIndex;

    /** Sets the number of worker threads used for the closest-pair search; must be at least 1. */
    public void setThreads(int threads) {
        if (threads < 1) {
            throw new IllegalArgumentException("threads must be at least 1: " + threads);
        }
        this.threads = threads;
    }

    @Override
    public void setDistanceCalculator(BiFunction<Point, Point, Double> distance) {
        this.distance = distance;
    }

    @Override
    public void accept(Supplier<Point> pointSupplier) {
        points.clear();
        Point point;
        while ((point = pointSupplier.get()) != null) {
            points.add(point);
        }
        closest = ClosestPair.parallel(points, distance::apply, threads).orElse(null);
        nextIndex = 0;
    }

    /** Next surviving point, or {@code null} once all have been returned. */
    @Override
    public Point get() {
        while (nextIndex < points.size()) {
            int index = nextIndex++;
            if (closest == null || (index != closest.first() && index != closest.second())) {
                return points.get(index);
            }
        }
        return null;
    }

    /** The pair removed by the last {@link #accept} call, if there were at least two points. */
    public java.util.Optional<PointPair> removedPair() {
        return java.util.Optional.ofNullable(closest);
    }
}
