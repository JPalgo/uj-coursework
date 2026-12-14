package coursework.calculator;

import java.util.Objects;

/**
 * Accumulator machine: one accumulator register, {@value #MEMORY_SIZE} memory cells and a bounded stack.
 *
 * <p>Out-of-range memory indices raise {@link IndexOutOfBoundsException}; pushing onto a full stack or
 * pulling from an empty one raises {@link IllegalStateException} instead of silently doing nothing.
 */
public final class AccumulatorCalculator implements CalculatorOperations {

    private int accumulator;
    private final int[] memory = new int[MEMORY_SIZE];
    private final int[] stack = new int[STACK_SIZE];
    private int stackSize;

    public AccumulatorCalculator() {
        reset();
    }

    @Override
    public void setAccumulator(int value) {
        accumulator = value;
    }

    @Override
    public int getAccumulator() {
        return accumulator;
    }

    @Override
    public int getMemory(int index) {
        return memory[checkCell(index)];
    }

    @Override
    public void accumulatorToMemory(int index) {
        memory[checkCell(index)] = accumulator;
    }

    @Override
    public void addToAccumulator(int value) {
        accumulator += value;
    }

    @Override
    public void subtractFromAccumulator(int value) {
        accumulator -= value;
    }

    @Override
    public void addMemoryToAccumulator(int index) {
        accumulator += memory[checkCell(index)];
    }

    @Override
    public void subtractMemoryFromAccumulator(int index) {
        accumulator -= memory[checkCell(index)];
    }

    @Override
    public void exchangeMemoryWithAccumulator(int index) {
        int cell = checkCell(index);
        int previous = accumulator;
        accumulator = memory[cell];
        memory[cell] = previous;
    }

    @Override
    public void pushAccumulatorOnStack() {
        if (stackSize == STACK_SIZE) {
            throw new IllegalStateException("stack overflow");
        }
        stack[stackSize++] = accumulator;
    }

    @Override
    public void pullAccumulatorFromStack() {
        if (stackSize == 0) {
            throw new IllegalStateException("stack underflow");
        }
        accumulator = stack[--stackSize];
    }

    @Override
    public void reset() {
        accumulator = 0;
        stackSize = 0;
        java.util.Arrays.fill(memory, 0);
        java.util.Arrays.fill(stack, 0);
    }

    private static int checkCell(int index) {
        return Objects.checkIndex(index, MEMORY_SIZE);
    }
}
