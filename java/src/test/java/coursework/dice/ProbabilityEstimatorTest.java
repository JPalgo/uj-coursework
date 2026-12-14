package coursework.dice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class ProbabilityEstimatorTest {

    /** A clock that advances by one "millisecond" every time it is read, so the budget is roughly the trial count. */
    private static AtomicLong ticking() {
        return new AtomicLong();
    }

    private static ProbabilityEstimator fairDie(long trials, long seed) {
        Random random = new Random(seed);
        AtomicLong clock = ticking();
        return new ProbabilityEstimator(() -> random.nextInt(6) + 1, trials, clock::getAndIncrement);
    }

    @Test
    void sumOfTwoDiceApproachesTheTrueDistribution() {
        Map<Integer, Double> estimate = fairDie(200_000, 1).sumDistribution(2);
        assertEquals(6.0 / 36, estimate.get(7), 0.01);
        assertEquals(1.0 / 36, estimate.get(2), 0.005);
        assertEquals(1.0, estimate.values().stream().mapToDouble(Double::doubleValue).sum(), 1e-9);
    }

    @Test
    void exactSequenceProbability() {
        assertEquals(1.0 / 36, fairDie(200_000, 2).probabilityOfSequence(List.of(3, 5)), 0.005);
    }

    @Test
    void anyOrderIsTwiceAsLikelyForDistinctFaces() {
        assertEquals(2.0 / 36, fairDie(200_000, 3).probabilityOfSet(Set.of(3, 5)), 0.007);
    }

    @Test
    void deterministicDiceGiveCertainties() {
        AtomicLong clock = ticking();
        ProbabilityEstimator always4 = new ProbabilityEstimator(() -> 4, 50, clock::getAndIncrement);
        assertEquals(1.0, always4.probabilityOfSequence(List.of(4, 4, 4)));
        assertEquals(0.0, always4.probabilityOfSet(Set.of(4, 5)));
        assertEquals(Map.of(12, 1.0), always4.sumDistribution(3));
    }

    @Test
    void atLeastOneTrialIsAlwaysRunEvenWithZeroBudget() {
        AtomicLong clock = ticking();
        ProbabilityEstimator estimator = new ProbabilityEstimator(() -> 1, 0, clock::getAndIncrement);
        assertEquals(1.0, estimator.probabilityOfSequence(List.of(1)));
    }

    @Test
    void realClockStopsWithinTheBudget() {
        Random random = new Random(5);
        ProbabilityEstimator estimator = new ProbabilityEstimator(() -> random.nextInt(6) + 1, 30);
        long start = System.nanoTime();
        double p = estimator.probabilityOfSequence(List.of(1));
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        assertTrue(p > 0.1 && p < 0.25, "p=" + p);
        assertTrue(elapsedMs < 2_000, "took " + elapsedMs + " ms");
    }
}
