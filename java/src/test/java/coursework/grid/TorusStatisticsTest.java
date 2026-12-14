package coursework.grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TorusStatisticsTest {

    @Test
    void distancesWrapAroundTheEdges() {
        TorusStatistics grid = new TorusStatistics(10);
        assertEquals(1, grid.squaredDistance(new Position(0, 0), new Position(0, 9)));
        assertEquals(2, grid.squaredDistance(new Position(0, 0), new Position(9, 9)));
        assertEquals(25 + 25, grid.squaredDistance(new Position(0, 0), new Position(5, 5)));
        assertEquals(0, grid.squaredDistance(new Position(3, 4), new Position(3, 4)));
    }

    @Test
    void oddSideLengthsUseTheShorterWay() {
        TorusStatistics grid = new TorusStatistics(5);
        assertEquals(4, grid.squaredDistance(new Position(0, 0), new Position(0, 3)));
        assertEquals(4, grid.squaredDistance(new Position(0, 0), new Position(3, 0)));
    }

    @Test
    void neighbourStatisticsGroupByNumberAndDistance() {
        TorusStatistics grid = new TorusStatistics(10);
        grid.addNumbers(Map.of(
                7, Set.of(new Position(0, 1), new Position(9, 0), new Position(5, 5)),
                8, Set.of(new Position(0, 0), new Position(1, 1))));
        Map<Integer, Map<Integer, Integer>> stats = grid.neighbours(new Position(0, 0), 2);
        assertEquals(Map.of(1, 2), stats.get(7));       // (0,1) and the wrapped (9,0); (5,5) is too far
        assertEquals(Map.of(0, 1, 2, 1), stats.get(8)); // the reference cell itself, plus a diagonal
        assertEquals(2, stats.size());
    }

    @Test
    void numbersOutOfRangeAreOmitted() {
        TorusStatistics grid = new TorusStatistics(10);
        grid.addNumbers(Map.of(1, Set.of(new Position(5, 5))));
        assertEquals(Map.of(), grid.neighbours(new Position(0, 0), 3));
    }

    @Test
    void rejectsNonPositiveSide() {
        assertThrows(IllegalArgumentException.class, () -> new TorusStatistics(0));
    }
}
