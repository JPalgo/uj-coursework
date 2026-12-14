package coursework.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.ToDoubleBiFunction;
import org.junit.jupiter.api.Test;

class ClosestPairTest {

    private static final ToDoubleBiFunction<Point, Point> EUCLIDEAN = Point::euclidean;
    private static final ToDoubleBiFunction<Point, Point> MANHATTAN =
            (a, b) -> Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y());

    private static List<Point> randomPoints(Random random, int n, double range) {
        List<Point> points = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            points.add(new Point(random.nextDouble() * range, random.nextDouble() * range));
        }
        return points;
    }

    @Test
    void smallInputsHaveNoOrOnePair() {
        assertEquals(Optional.empty(), ClosestPair.bruteForce(List.of(), EUCLIDEAN));
        assertEquals(Optional.empty(), ClosestPair.parallel(List.of(), EUCLIDEAN, 4));
        assertEquals(Optional.empty(), ClosestPair.parallel(List.of(new Point(1, 1)), EUCLIDEAN, 4));
        PointPair pair = ClosestPair.parallel(List.of(new Point(0, 0), new Point(3, 4)), EUCLIDEAN, 4).orElseThrow();
        assertEquals(new PointPair(0, 1, 5.0), pair);
    }

    @Test
    void findsTheObviousPair() {
        List<Point> points = List.of(new Point(0, 0), new Point(100, 100), new Point(50, 50), new Point(50.5, 50));
        PointPair pair = ClosestPair.parallel(points, EUCLIDEAN, 3).orElseThrow();
        assertEquals(2, pair.first());
        assertEquals(3, pair.second());
        assertEquals(0.5, pair.distance(), 1e-12);
    }

    @Test
    void parallelMatchesBruteForceOnRandomInputs() {
        Random random = new Random(12345);
        for (int n : new int[] {2, 3, 4, 5, 17, 100, 333}) {
            List<Point> points = randomPoints(random, n, 1000);
            for (ToDoubleBiFunction<Point, Point> distance : List.of(EUCLIDEAN, MANHATTAN)) {
                PointPair expected = ClosestPair.bruteForce(points, distance).orElseThrow();
                for (int threads : new int[] {1, 2, 3, 4, 7, 16, 1000}) {
                    assertEquals(expected, ClosestPair.parallel(points, distance, threads).orElseThrow(),
                            "n=" + n + " threads=" + threads);
                }
            }
        }
    }

    @Test
    void tiesAndDuplicatesAreResolvedIdentically() {
        // integer lattice: lots of equidistant pairs
        List<Point> lattice = new ArrayList<>();
        for (int x = 0; x < 12; x++) {
            for (int y = 0; y < 12; y++) {
                lattice.add(new Point(x, y));
            }
        }
        Collections.shuffle(lattice, new Random(7));
        PointPair expected = ClosestPair.bruteForce(lattice, EUCLIDEAN).orElseThrow();
        for (int threads : new int[] {1, 2, 5, 8}) {
            assertEquals(expected, ClosestPair.parallel(lattice, EUCLIDEAN, threads).orElseThrow());
        }

        // duplicates: distance-0 pair
        List<Point> withDuplicates = new ArrayList<>(lattice);
        withDuplicates.add(new Point(5, 5));
        withDuplicates.add(new Point(5, 5));
        PointPair dup = ClosestPair.parallel(withDuplicates, EUCLIDEAN, 4).orElseThrow();
        assertEquals(0.0, dup.distance());
        assertEquals(dup, ClosestPair.bruteForce(withDuplicates, EUCLIDEAN).orElseThrow());
    }

    @Test
    void worksWithMoreThreadsThanPoints() {
        List<Point> points = List.of(new Point(0, 0), new Point(1, 0), new Point(5, 5));
        assertEquals(new PointPair(0, 1, 1.0), ClosestPair.parallel(points, EUCLIDEAN, 64).orElseThrow());
    }

    @Test
    void rejectsInvalidThreadCount() {
        assertThrows(IllegalArgumentException.class, () -> ClosestPair.parallel(List.of(), EUCLIDEAN, 0));
    }

    @Test
    void failuresInTheDistanceFunctionPropagate() {
        List<Point> points = randomPoints(new Random(1), 10, 10);
        IllegalStateException e = assertThrows(IllegalStateException.class, () ->
                ClosestPair.parallel(points, (a, b) -> {
                    throw new UnsupportedOperationException("boom");
                }, 3));
        assertTrue(e.getCause() instanceof UnsupportedOperationException);
    }
}
