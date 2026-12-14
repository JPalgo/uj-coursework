package coursework.calculator;

import java.io.IOException;

/** Source of input lines for the {@code INPUT} statement. */
@FunctionalInterface
public interface LineReader {
    /** Returns the next line, or {@code null} at end of input. */
    String readLine() throws IOException;
}
