package coursework.geometry;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.ToDoubleBiFunction;

/**
 * Closest-pair search by exhaustive comparison, in a sequential and a thread-pool version.
 *
 * <p>Both are O(n^2) in the number of distance evaluations and accept an arbitrary (not necessarily
 * Euclidean, not necessarily a metric) distance function, which rules out the O(n log n) divide-and-conquer
 * algorithm. The parallel version only changes the constant: the work is split over a fixed thread pool.
 * The distance function must therefore be thread-safe (a pure function is fine).
 *
 * <p>Both versions return exactly the same pair, including on ties.
 */
public final class ClosestPair {

    private ClosestPair() {
    }

    /** Reference implementation: single-threaded nested loops. */
    public static Optional<PointPair> bruteForce(List<Point> points, ToDoubleBiFunction<Point, Point> distance) {
        return Optional.ofNullable(scanRows(points, distance, 0, 1));
    }

    /**
     * Splits the rows of the upper-triangular comparison matrix over {@code threads} callables.
     *
     * <p>Row {@code i} costs {@code n - i - 1} comparisons, so contiguous blocks of rows would leave the
     * last thread nearly idle. Rows are therefore dealt out round-robin (task {@code t} takes rows
     * {@code t, t + threads, ...}), which balances the load without any scheduling logic.
     */
    public static Optional<PointPair> parallel(
            List<Point> points, ToDoubleBiFunction<Point, Point> distance, int threads) {
        if (threads < 1) {
            throw new IllegalArgumentException("threads must be >= 1");
        }
        if (points.size() < 2) {
            return Optional.empty();
        }
        int taskCount = Math.min(threads, points.size() - 1);
        ExecutorService executor = Executors.newFixedThreadPool(taskCount);
        try {
            List<Callable<PointPair>> tasks = new ArrayList<>();
            for (int t = 0; t < taskCount; t++) {
                int firstRow = t;
                tasks.add(() -> scanRows(points, distance, firstRow, taskCount));
            }
            PointPair best = null;
            for (Future<PointPair> future : executor.invokeAll(tasks)) {
                best = better(best, future.get());
            }
            return Optional.ofNullable(best);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("closest-pair search interrupted", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("distance function failed", e.getCause());
        } finally {
            executor.shutdownNow();
        }
    }

    /** Parallel search using one thread per available processor. */
    public static Optional<PointPair> parallel(List<Point> points, ToDoubleBiFunction<Point, Point> distance) {
        return parallel(points, distance, Runtime.getRuntime().availableProcessors());
    }

    private static PointPair scanRows(
            List<Point> points, ToDoubleBiFunction<Point, Point> distance, int firstRow, int rowStep) {
        PointPair best = null;
        for (int i = firstRow; i < points.size() - 1; i += rowStep) {
            Point a = points.get(i);
            for (int j = i + 1; j < points.size(); j++) {
                double d = distance.applyAsDouble(a, points.get(j));
                if (best == null || d < best.distance()) {
                    best = new PointPair(i, j, d);
                }
            }
        }
        return best;
    }

    /** Smaller distance wins; on a tie the lexicographically smaller (first, second) index pair wins. */
    private static PointPair better(PointPair current, PointPair candidate) {
        if (candidate == null) {
            return current;
        }
        if (current == null || candidate.distance() < current.distance()) {
            return candidate;
        }
        if (candidate.distance() == current.distance()
                && (candidate.first() < current.first()
                    || (candidate.first() == current.first() && candidate.second() < current.second()))) {
            return candidate;
        }
        return current;
    }
}
