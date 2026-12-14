package coursework.calculator;

/** Raised for syntax and runtime errors in a BASIC program; carries the offending line number when known. */
public class BasicException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int line;

    public BasicException(String message) {
        this(message, -1);
    }

    public BasicException(String message, int line) {
        super(line >= 0 ? "line " + line + ": " + message : message);
        this.line = line;
    }

    /** Program line the error occurred on, or {@code -1} if not applicable. */
    public int getLine() {
        return line;
    }
}
