package coursework;

import coursework.calculator.BasicInterpreter;
import coursework.geometry.ClosestPair;
import coursework.geometry.Point;
import java.io.BufferedReader;
import java.io.StringReader;
import java.util.List;
import java.util.Locale;

/** Tiny end-to-end tour of the library: {@code ./gradlew run}. */
public final class Demo {

    private Demo() {
    }

    public static void main(String[] args) {
        String program = String.join("\n",
                "10 LET n = 5",
                "20 LET total = 0",
                "30 LET total = total + n * n",
                "40 LET n = n - 1",
                "50 IF n > 0 THEN 30",
                "60 PRINT \"sum of squares 1..5:\"",
                "70 PRINT total");
        BasicInterpreter interpreter = new BasicInterpreter();
        interpreter.load(new BufferedReader(new StringReader(program)));
        interpreter.setStdout(System.out::println);
        interpreter.run();

        List<Point> points = List.of(new Point(0, 0), new Point(10, 10), new Point(3, 4), new Point(3.5, 4.2));
        ClosestPair.parallel(points, Point::euclidean).ifPresent(pair ->
                System.out.printf(Locale.ROOT, "closest pair: %s and %s (distance %.3f)%n",
                        points.get(pair.first()), points.get(pair.second()), pair.distance()));
    }
}
