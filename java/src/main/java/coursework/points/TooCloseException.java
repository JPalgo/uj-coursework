package coursework.points;

import coursework.geometry.Point;
import java.util.List;

/** Thrown when points violate the minimum-distance rule; carries the offending points. */
public class TooCloseException extends Exception {

    private static final long serialVersionUID = 1L;

    private final transient List<Point> points;

    public TooCloseException(List<Point> points) {
        super("points closer than the allowed minimum distance: " + points);
        this.points = List.copyOf(points);
    }

    /** The conflicting points (for {@code addPoint}: the rejected point first, then the points it clashed with). */
    public List<Point> getPoints() {
        return points;
    }
}
