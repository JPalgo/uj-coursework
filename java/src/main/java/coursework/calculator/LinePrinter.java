package coursework.calculator;

/** Sink for the lines produced by the {@code PRINT} statement. */
@FunctionalInterface
public interface LinePrinter {
    void printLine(String line);
}
