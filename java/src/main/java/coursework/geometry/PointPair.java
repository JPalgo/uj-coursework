package coursework.geometry;

/**
 * A pair of points identified by their positions in the input list.
 *
 * <p>Indices (not {@code equals}) identify the pair, so duplicate points are handled correctly and ties
 * are broken deterministically: the pair with the smallest {@code first}, then smallest {@code second}, wins.
 */
public record PointPair(int first, int second, double distance) {
}
