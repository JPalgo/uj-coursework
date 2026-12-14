package coursework.calculator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Interpreter for a small line-numbered BASIC dialect.
 *
 * <pre>
 * 10 LET x = (a + 3) * 2
 * 20 INPUT n
 * 30 PRINT "hello"          PRINT x * 2
 * 40 IF x &lt; 100 THEN 10     (THEN and GOTO are interchangeable; operators = &lt; &gt; &lt;= &gt;= &lt;&gt;)
 * 50 GOSUB 200              RETURN
 * 60 GOTO 10
 * 70 END
 * </pre>
 *
 * Programs are stored sorted by line number, so "the next line" is a {@link TreeMap#higherKey} lookup.
 * Execution is bounded by a step limit so a runaway {@code GOTO} loop fails with an exception instead of hanging.
 */
public final class BasicInterpreter {

    public static final long DEFAULT_MAX_STEPS = 1_000_000L;

    private static final Pattern IF_STATEMENT = Pattern.compile(
            "^(.+?)\\s*(<=|>=|<>|=|<|>)\\s*(.+?)\\s+(?:THEN|GOTO)\\s+(\\d+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z][A-Za-z0-9_]*");

    private final TreeMap<Integer, String> program = new TreeMap<>();
    private final Map<String, Integer> variables = new HashMap<>();
    private final Deque<Integer> callStack = new ArrayDeque<>();
    private LineReader input = () -> null;
    private LinePrinter output = line -> { };
    private long maxSteps = DEFAULT_MAX_STEPS;

    /** Loads program text, one {@code <number> <statement>} per line; blank lines are ignored. */
    public void load(BufferedReader reader) {
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                int space = line.indexOf(' ');
                if (space < 0) {
                    throw new BasicException("missing statement: '" + line + "'");
                }
                int number;
                try {
                    number = Integer.parseInt(line.substring(0, space));
                } catch (NumberFormatException e) {
                    throw new BasicException("invalid line number: '" + line.substring(0, space) + "'");
                }
                program.put(number, line.substring(space + 1).trim());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void setStdin(LineReader input) {
        this.input = input;
    }

    public void setStdout(LinePrinter output) {
        this.output = output;
    }

    public void setMaxSteps(long maxSteps) {
        this.maxSteps = maxSteps;
    }

    /** Runs from the lowest line number. */
    public void run() {
        if (program.isEmpty()) {
            return;
        }
        run(program.firstKey());
    }

    /** Runs starting at {@code startLine} until {@code END}, the last line, or an error. */
    public void run(int startLine) {
        variables.clear();
        callStack.clear();
        Integer current = startLine;
        long steps = 0;
        while (current != null) {
            if (++steps > maxSteps) {
                throw new BasicException("step limit of " + maxSteps + " exceeded", current);
            }
            String statement = program.get(current);
            if (statement == null) {
                throw new BasicException("no such line", current);
            }
            try {
                current = execute(current, statement);
            } catch (BasicException e) {
                throw e.getLine() >= 0 ? e : new BasicException(e.getMessage(), current);
            } catch (ArithmeticException e) {
                throw new BasicException("arithmetic overflow", current);
            }
        }
    }

    /** Value of a variable after (or during) a run; empty if it was never assigned. */
    public java.util.OptionalInt variable(String name) {
        Integer value = variables.get(name.toUpperCase(Locale.ROOT));
        return value == null ? java.util.OptionalInt.empty() : java.util.OptionalInt.of(value);
    }

    /** Executes one statement and returns the next line to run, or {@code null} to stop. */
    private Integer execute(int line, String statement) {
        String[] parts = statement.split("\\s+", 2);
        String keyword = parts[0].toUpperCase(Locale.ROOT);
        String argument = parts.length > 1 ? parts[1].trim() : "";
        switch (keyword) {
            case "LET" -> assign(argument);
            case "PRINT" -> print(argument);
            case "INPUT" -> readInput(argument);
            case "GOTO" -> {
                return parseTarget(argument);
            }
            case "IF" -> {
                Integer target = branch(argument);
                if (target != null) {
                    return target;
                }
            }
            case "GOSUB" -> {
                callStack.push(line);
                return parseTarget(argument);
            }
            case "RETURN" -> {
                if (callStack.isEmpty()) {
                    throw new BasicException("RETURN without GOSUB");
                }
                return program.higherKey(callStack.pop());
            }
            case "END" -> {
                return null;
            }
            case "REM" -> { }
            default -> throw new BasicException("unknown statement '" + keyword + "'");
        }
        return program.higherKey(line);
    }

    private void assign(String argument) {
        int equals = argument.indexOf('=');
        if (equals < 0) {
            throw new BasicException("LET requires '='");
        }
        String name = variableName(argument.substring(0, equals));
        variables.put(name, ExpressionEvaluator.evaluate(argument.substring(equals + 1), variables));
    }

    private void print(String argument) {
        if (argument.length() >= 2 && argument.startsWith("\"") && argument.endsWith("\"")) {
            output.printLine(argument.substring(1, argument.length() - 1));
        } else {
            output.printLine(Integer.toString(ExpressionEvaluator.evaluate(argument, variables)));
        }
    }

    private void readInput(String argument) {
        String name = variableName(argument);
        String text;
        try {
            text = input.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (text == null) {
            throw new BasicException("INPUT: end of input");
        }
        try {
            variables.put(name, Integer.parseInt(text.trim()));
        } catch (NumberFormatException e) {
            throw new BasicException("INPUT: not an integer: '" + text.trim() + "'");
        }
    }

    private Integer branch(String argument) {
        Matcher matcher = IF_STATEMENT.matcher(argument);
        if (!matcher.matches()) {
            throw new BasicException("malformed IF: '" + argument + "'");
        }
        int left = ExpressionEvaluator.evaluate(matcher.group(1), variables);
        int right = ExpressionEvaluator.evaluate(matcher.group(3), variables);
        boolean holds = switch (matcher.group(2)) {
            case "=" -> left == right;
            case "<" -> left < right;
            case ">" -> left > right;
            case "<=" -> left <= right;
            case ">=" -> left >= right;
            default -> left != right;
        };
        return holds ? parseTarget(matcher.group(4)) : null;
    }

    private static int parseTarget(String argument) {
        try {
            return Integer.parseInt(argument.trim());
        } catch (NumberFormatException e) {
            throw new BasicException("invalid line number: '" + argument + "'");
        }
    }

    private static String variableName(String text) {
        String name = text.trim();
        if (!IDENTIFIER.matcher(name).matches()) {
            throw new BasicException("invalid variable name '" + name + "'");
        }
        return name.toUpperCase(Locale.ROOT);
    }
}
