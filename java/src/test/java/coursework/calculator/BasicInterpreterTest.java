package coursework.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.Test;

class BasicInterpreterTest {

    private static List<String> run(String program, String... inputs) {
        BasicInterpreter interpreter = new BasicInterpreter();
        interpreter.load(new BufferedReader(new StringReader(program)));
        List<String> out = new ArrayList<>();
        Deque<String> in = new ArrayDeque<>(List.of(inputs));
        interpreter.setStdout(out::add);
        interpreter.setStdin(in::poll);
        interpreter.run();
        return out;
    }

    private static String lines(String... lines) {
        return String.join("\n", lines);
    }

    @Test
    void printsStringLiteralsAndExpressions() {
        List<String> out = run(lines(
                "10 PRINT \"hello\"",
                "20 LET x = 2 + 3 * 4",
                "30 PRINT x",
                "40 PRINT (x - 4) * -2"));
        assertEquals(List.of("hello", "14", "-20"), out);
    }

    @Test
    void loopComputesFactorial() {
        List<String> out = run(lines(
                "10 LET n = 5",
                "20 LET f = 1",
                "30 IF n < 2 THEN 70",
                "40 LET f = f * n",
                "50 LET n = n - 1",
                "60 GOTO 30",
                "70 PRINT f"));
        assertEquals(List.of("120"), out);
    }

    @Test
    void linesAreExecutedInNumericOrderRegardlessOfFileOrder() {
        List<String> out = run(lines("30 PRINT 3", "10 PRINT 1", "20 PRINT 2"));
        assertEquals(List.of("1", "2", "3"), out);
    }

    @Test
    void gosubReturnsToTheLineAfterTheCall() {
        List<String> out = run(lines(
                "10 GOSUB 100",
                "20 PRINT \"back\"",
                "30 GOSUB 100",
                "40 END",
                "100 PRINT \"sub\"",
                "110 RETURN"));
        assertEquals(List.of("sub", "back", "sub"), out);
    }

    @Test
    void inputReadsIntegers() {
        List<String> out = run(lines("10 INPUT a", "20 INPUT b", "30 PRINT a * b"), "6", " 7 ");
        assertEquals(List.of("42"), out);
    }

    @Test
    void allComparisonOperators() {
        String[][] cases = {
            {"3 = 3", "yes"}, {"3 = 4", "no"}, {"3 < 4", "yes"}, {"4 < 3", "no"},
            {"4 > 3", "yes"}, {"3 > 4", "no"}, {"3 <= 3", "yes"}, {"4 <= 3", "no"},
            {"3 >= 3", "yes"}, {"2 >= 3", "no"}, {"2 <> 3", "yes"}, {"3 <> 3", "no"},
        };
        for (String[] c : cases) {
            List<String> out = run(lines(
                    "10 IF " + c[0] + " GOTO 40",
                    "20 PRINT \"no\"",
                    "30 END",
                    "40 PRINT \"yes\""));
            assertEquals(List.of(c[1]), out, c[0]);
        }
    }

    @Test
    void falseIfOnLastLineEndsTheProgramCleanly() {
        // regression: the "next line" lookup used to return null and then fail while unboxing
        assertEquals(List.of(), run("10 IF 1 = 2 THEN 10"));
    }

    @Test
    void keywordsAndVariablesAreCaseInsensitive() {
        assertEquals(List.of("5"), run(lines("10 let Abc = 5", "20 print aBC")));
    }

    @Test
    void remIsIgnored() {
        assertEquals(List.of("1"), run(lines("10 REM a comment", "20 PRINT 1")));
    }

    @Test
    void divisionByZeroIsReportedWithLineNumber() {
        BasicException e = assertThrows(BasicException.class, () -> run(lines("10 PRINT 1", "20 PRINT 1 / 0")));
        assertEquals(20, e.getLine());
    }

    @Test
    void undefinedVariableIsAnError() {
        assertThrows(BasicException.class, () -> run("10 PRINT y"));
    }

    @Test
    void arithmeticOverflowIsAnError() {
        assertThrows(BasicException.class, () -> run("10 PRINT 2147483647 + 1"));
    }

    @Test
    void jumpToMissingLineIsAnError() {
        assertThrows(BasicException.class, () -> run("10 GOTO 99"));
    }

    @Test
    void returnWithoutGosubIsAnError() {
        assertThrows(BasicException.class, () -> run("10 RETURN"));
    }

    @Test
    void invalidInputIsAnError() {
        assertThrows(BasicException.class, () -> run("10 INPUT a", "abc"));
        assertThrows(BasicException.class, () -> run("10 INPUT a"));
    }

    @Test
    void infiniteLoopHitsTheStepLimit() {
        BasicInterpreter interpreter = new BasicInterpreter();
        interpreter.load(new BufferedReader(new StringReader("10 GOTO 10")));
        interpreter.setMaxSteps(1_000);
        assertThrows(BasicException.class, interpreter::run);
    }

    @Test
    void syntaxErrorsAreReported() {
        assertThrows(BasicException.class, () -> run("10 LET x"));
        assertThrows(BasicException.class, () -> run("10 LET x = (1 + 2"));
        assertThrows(BasicException.class, () -> run("10 FROB 1"));
        assertThrows(BasicException.class, () -> run("x PRINT 1"));
    }

    @Test
    void variablesAreExposedAfterTheRun() {
        BasicInterpreter interpreter = new BasicInterpreter();
        interpreter.load(new BufferedReader(new StringReader("10 LET answer = 6 * 7")));
        interpreter.run();
        assertEquals(42, interpreter.variable("ANSWER").getAsInt());
        assertFalse(interpreter.variable("missing").isPresent());
    }
}
