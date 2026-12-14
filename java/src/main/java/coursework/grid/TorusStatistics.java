package coursework.grid;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Neighbourhood statistics on a square grid whose edges wrap around (a torus).
 *
 * <p>Distances are squared Euclidean distances using the shortest way round on each axis, so on a grid of
 * side 10 the cells in columns 0 and 9 are neighbours (horizontal distance 1, not 9).
 */
public final class TorusStatistics {

    private final int side;
    private final Map<Integer, Set<Position>> positionsByNumber = new HashMap<>();

    public TorusStatistics(int side) {
        if (side < 1) {
            throw new IllegalArgumentException("side must be >= 1");
        }
        this.side = side;
    }

    /** Registers where each number occurs; replaces any previously registered data. */
    public void addNumbers(Map<Integer, Set<Position>> positions) {
        positionsByNumber.clear();
        positions.forEach((number, cells) -> positionsByNumber.put(number, Set.copyOf(cells)));
    }

    /**
     * For every number, how many of its occurrences lie at each squared distance (0..{@code maxSquaredDistance})
     * from {@code reference}. A number sitting on the reference cell itself is counted at distance 0.
     * Numbers with no occurrence in range are omitted.
     */
    public Map<Integer, Map<Integer, Integer>> neighbours(Position reference, int maxSquaredDistance) {
        Map<Integer, Map<Integer, Integer>> statistics = new HashMap<>();
        positionsByNumber.forEach((number, cells) -> {
            for (Position cell : cells) {
                int distance = squaredDistance(reference, cell);
                if (distance <= maxSquaredDistance) {
                    statistics.computeIfAbsent(number, k -> new HashMap<>()).merge(distance, 1, Integer::sum);
                }
            }
        });
        return statistics;
    }

    /** Squared wrap-around distance between two cells. */
    public int squaredDistance(Position a, Position b) {
        int dRow = wrap(b.row() - a.row());
        int dCol = wrap(b.col() - a.col());
        return dRow * dRow + dCol * dCol;
    }

    private int wrap(int delta) {
        int d = Math.floorMod(delta, side);
        return Math.min(d, side - d);
    }
}
