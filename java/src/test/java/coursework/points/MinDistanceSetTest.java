package coursework.points;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import coursework.geometry.Point;
import java.util.List;
import org.junit.jupiter.api.Test;

class MinDistanceSetTest {

    @Test
    void acceptsPointsFarEnoughApart() throws TooCloseException {
        MinDistanceSet set = new MinDistanceSet();
        set.addPoint(new Point(0, 0));
        set.addPoint(new Point(1, 0)); // exactly the minimum distance is allowed
        assertEquals(List.of(new Point(0, 0), new Point(1, 0)), set.getPoints());
    }

    @Test
    void rejectsTooClosePointAndReportsAllConflicts() throws TooCloseException {
        MinDistanceSet set = new MinDistanceSet();
        set.setMinDistanceAllowed(2);
        set.addPoint(new Point(0, 0));
        set.addPoint(new Point(3, 0));
        TooCloseException e = assertThrows(TooCloseException.class, () -> set.addPoint(new Point(1.5, 0)));
        assertEquals(List.of(new Point(1.5, 0), new Point(0, 0), new Point(3, 0)), e.getPoints());
        assertEquals(2, set.getPoints().size());
    }

    @Test
    void raisingTheMinimumEvictsViolators() throws TooCloseException {
        MinDistanceSet set = new MinDistanceSet();
        set.addPoint(new Point(0, 0));
        set.addPoint(new Point(2, 0));
        set.addPoint(new Point(10, 0));
        TooCloseException e = assertThrows(TooCloseException.class, () -> set.setMinDistanceAllowed(3));
        assertEquals(List.of(new Point(0, 0), new Point(2, 0)), e.getPoints());
        assertEquals(List.of(new Point(10, 0)), set.getPoints());
    }

    @Test
    void changingTheMeasureRevalidates() throws TooCloseException {
        MinDistanceSet set = new MinDistanceSet();
        set.addPoint(new Point(0, 0));
        set.addPoint(new Point(1, 1)); // Euclidean 1.41, Chebyshev 1
        set.setDistanceMeasure((a, b) -> Math.max(Math.abs(a.x() - b.x()), Math.abs(a.y() - b.y())));
        assertEquals(2, set.getPoints().size());
        assertThrows(TooCloseException.class, () -> set.setDistanceMeasure((a, b) -> 0.5));
        assertEquals(List.of(), set.getPoints());
    }

    @Test
    void sortedPointsAreOrderedByDistanceFromReference() throws TooCloseException {
        MinDistanceSet set = new MinDistanceSet();
        set.addPoint(new Point(10, 0));
        set.addPoint(new Point(2, 0));
        set.addPoint(new Point(5, 0));
        assertEquals(List.of(new Point(2, 0), new Point(5, 0), new Point(10, 0)),
                set.getSortedPoints(new Point(0, 0)));
        assertEquals(List.of(new Point(10, 0), new Point(5, 0), new Point(2, 0)),
                set.getSortedPoints(new Point(12, 0)));
    }

    @Test
    void rejectsNegativeMinimum() {
        assertThrows(IllegalArgumentException.class, () -> new MinDistanceSet().setMinDistanceAllowed(-1));
    }
}
