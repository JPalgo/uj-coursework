package coursework.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccumulatorCalculatorTest {

    private AccumulatorCalculator calc;

    @BeforeEach
    void setUp() {
        calc = new AccumulatorCalculator();
    }

    @Test
    void arithmeticOnAccumulatorAndMemory() {
        calc.setAccumulator(10);
        calc.accumulatorToMemory(3);
        calc.addToAccumulator(5);
        calc.subtractFromAccumulator(2);
        assertEquals(13, calc.getAccumulator());
        calc.addMemoryToAccumulator(3);
        assertEquals(23, calc.getAccumulator());
        calc.subtractMemoryFromAccumulator(3);
        assertEquals(13, calc.getAccumulator());
    }

    @Test
    void exchangeSwapsAccumulatorAndCell() {
        calc.setAccumulator(7);
        calc.accumulatorToMemory(0);
        calc.setAccumulator(99);
        calc.exchangeMemoryWithAccumulator(0);
        assertEquals(7, calc.getAccumulator());
        assertEquals(99, calc.getMemory(0));
    }

    @Test
    void stackIsLastInFirstOut() {
        calc.setAccumulator(1);
        calc.pushAccumulatorOnStack();
        calc.setAccumulator(2);
        calc.pushAccumulatorOnStack();
        calc.pullAccumulatorFromStack();
        assertEquals(2, calc.getAccumulator());
        calc.pullAccumulatorFromStack();
        assertEquals(1, calc.getAccumulator());
    }

    @Test
    void stackOverflowAndUnderflowAreReported() {
        assertThrows(IllegalStateException.class, calc::pullAccumulatorFromStack);
        for (int i = 0; i < CalculatorOperations.STACK_SIZE; i++) {
            calc.pushAccumulatorOnStack();
        }
        assertThrows(IllegalStateException.class, calc::pushAccumulatorOnStack);
    }

    @Test
    void memoryIndexIsBoundsChecked() {
        assertThrows(IndexOutOfBoundsException.class, () -> calc.getMemory(-1));
        assertThrows(IndexOutOfBoundsException.class,
                () -> calc.accumulatorToMemory(CalculatorOperations.MEMORY_SIZE));
    }

    @Test
    void resetClearsEverything() {
        calc.setAccumulator(5);
        calc.accumulatorToMemory(1);
        calc.pushAccumulatorOnStack();
        calc.reset();
        assertEquals(0, calc.getAccumulator());
        assertEquals(0, calc.getMemory(1));
        assertThrows(IllegalStateException.class, calc::pullAccumulatorFromStack);
    }
}
