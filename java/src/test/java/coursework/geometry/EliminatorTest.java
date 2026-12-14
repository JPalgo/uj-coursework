package coursework.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.Test;

class EliminatorTest {

    private static List<Point> drain(Eliminator eliminator, List<Point> input) {
        Iterator<Point> it = input.iterator();
        eliminator.accept(() -> it.hasNext() ? it.next() : null);
        List<Point> out = new ArrayList<>();
        for (Point p = eliminator.get(); p != null; p = eliminator.get()) {
            out.add(p);
        }
        return out;
    }

    @Test
    void dropsTheClosestPairAndKeepsOrder() {
        List<Point> input = List.of(
                new Point(0, 0), new Point(9, 9), new Point(4, 4), new Point(4.1, 4), new Point(20, 0));
        assertEquals(List.of(new Point(0, 0), new Point(9, 9), new Point(20, 0)), drain(new Eliminator(), input));
    }

    @Test
    void duplicatePointsAreRemovedByPositionNotByEquality() {
        List<Point> input = List.of(new Point(1, 1), new Point(7, 7), new Point(1, 1), new Point(1, 1));
        // the first two duplicates (indices 0 and 2) form the pair; the third survives
        assertEquals(List.of(new Point(7, 7), new Point(1, 1)), drain(new Eliminator(), input));
    }

    @Test
    void fewerThanTwoPointsAreReturnedUntouched() {
        assertEquals(List.of(), drain(new Eliminator(), List.of()));
        assertEquals(List.of(new Point(3, 3)), drain(new Eliminator(), List.of(new Point(3, 3))));
    }

    @Test
    void honoursACustomDistance() {
        Eliminator eliminator = new Eliminator();
        eliminator.setThreads(2);
        // "distance" = difference of x only, so (0,100) and (0.5,-100) are the closest pair
        eliminator.setDistanceCalculator((a, b) -> Math.abs(a.x() - b.x()));
        List<Point> input = List.of(new Point(0, 100), new Point(10, 0), new Point(0.5, -100));
        assertEquals(List.of(new Point(10, 0)), drain(eliminator, input));
        assertEquals(new PointPair(0, 2, 0.5), eliminator.removedPair().orElseThrow());
    }

    @Test
    void getReturnsNullWhenExhausted() {
        Eliminator eliminator = new Eliminator();
        drain(eliminator, List.of(new Point(0, 0), new Point(1, 1), new Point(5, 5)));
        assertNull(eliminator.get());
    }

    @Test
    void rejectsAThreadCountBelowOne() {
        Eliminator eliminator = new Eliminator();
        assertThrows(IllegalArgumentException.class, () -> eliminator.setThreads(0));
        assertThrows(IllegalArgumentException.class, () -> eliminator.setThreads(-3));
    }
}
