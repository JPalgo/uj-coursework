package coursework.geometry;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Stream-style point filter: points are pushed in with {@link #accept}, and after the closest pair has been
 * dropped the remaining points are pulled out with {@link #get}, which returns {@code null} when exhausted.
 */
public interface PointEliminator extends Supplier<Point> {

    /** Reads points from {@code pointSupplier} until it returns {@code null}, then locates the closest pair. */
    void accept(Supplier<Point> pointSupplier);

    void setDistanceCalculator(BiFunction<Point, Point, Double> distance);
}
