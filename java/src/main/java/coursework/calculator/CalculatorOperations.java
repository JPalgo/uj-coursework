package coursework.calculator;

/** Operations of a tiny accumulator machine with a memory bank and a hardware-style stack. */
public interface CalculatorOperations {

    int MEMORY_SIZE = 16;
    int STACK_SIZE = 8;

    void setAccumulator(int value);

    int getAccumulator();

    int getMemory(int index);

    void accumulatorToMemory(int index);

    void addToAccumulator(int value);

    void subtractFromAccumulator(int value);

    void addMemoryToAccumulator(int index);

    void subtractMemoryFromAccumulator(int index);

    void exchangeMemoryWithAccumulator(int index);

    void pushAccumulatorOnStack();

    void pullAccumulatorFromStack();

    void reset();
}
