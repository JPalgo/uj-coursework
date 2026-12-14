package coursework.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ExpressionEvaluatorTest {

    @Test
    void minValueDividedByMinusOneOverflowsInsteadOfWrappingSilently() {
        assertThrows(BasicException.class,
                () -> ExpressionEvaluator.evaluate("A / -1", Map.of("A", Integer.MIN_VALUE)));
        assertThrows(BasicException.class, () -> ExpressionEvaluator.evaluate("(-2147483647 - 1) / (0 - 1)", Map.of()));
    }

    @Test
    void divisionNearTheOverflowCaseStillWorks() {
        assertEquals(Integer.MAX_VALUE, ExpressionEvaluator.evaluate("A / -1", Map.of("A", -Integer.MAX_VALUE)));
        assertEquals(Integer.MIN_VALUE, ExpressionEvaluator.evaluate("A / 1", Map.of("A", Integer.MIN_VALUE)));
        assertEquals(0, ExpressionEvaluator.evaluate("A % -1", Map.of("A", Integer.MIN_VALUE)));
    }
}
