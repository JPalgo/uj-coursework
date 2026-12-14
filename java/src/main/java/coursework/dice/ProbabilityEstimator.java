package coursework.dice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongSupplier;

/**
 * Monte Carlo estimates of dice probabilities within a fixed wall-clock budget per estimate.
 *
 * <p>The clock is injected so tests can substitute a deterministic one. The budget is only checked between
 * trials: a trial that has started is always completed. (Abandoning a half-finished trial and counting it
 * as a miss would bias every estimate downwards.)
 */
public final class ProbabilityEstimator {

    private final Die die;
    private final long budgetMillis;
    private final LongSupplier clockMillis;

    public ProbabilityEstimator(Die die, long budgetMillis) {
        this(die, budgetMillis, System::currentTimeMillis);
    }

    public ProbabilityEstimator(Die die, long budgetMillis, LongSupplier clockMillis) {
        this.die = die;
        this.budgetMillis = budgetMillis;
        this.clockMillis = clockMillis;
    }

    /** Estimated distribution of the sum of {@code diceCount} dice: sum to probability. */
    public Map<Integer, Double> sumDistribution(int diceCount) {
        Map<Integer, Integer> counts = new HashMap<>();
        long trials = 0;
        long deadline = clockMillis.getAsLong() + budgetMillis;
        do {
            int sum = 0;
            for (int i = 0; i < diceCount; i++) {
                sum += die.roll();
            }
            counts.merge(sum, 1, Integer::sum);
            trials++;
        } while (clockMillis.getAsLong() < deadline);

        Map<Integer, Double> probabilities = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
            probabilities.put(entry.getKey(), entry.getValue() / (double) trials);
        }
        return probabilities;
    }

    /** Probability that rolling {@code sequence.size()} dice yields exactly this sequence, in order. */
    public double probabilityOfSequence(List<Integer> sequence) {
        return estimate(() -> {
            List<Integer> rolled = new ArrayList<>(sequence.size());
            for (int i = 0; i < sequence.size(); i++) {
                rolled.add(die.roll());
            }
            return rolled.equals(sequence);
        });
    }

    /** Probability that rolling {@code faces.size()} dice shows exactly these faces, in any order. */
    public double probabilityOfSet(Set<Integer> faces) {
        return estimate(() -> {
            Set<Integer> rolled = new HashSet<>();
            for (int i = 0; i < faces.size(); i++) {
                rolled.add(die.roll());
            }
            return rolled.equals(faces);
        });
    }

    private double estimate(java.util.function.BooleanSupplier trial) {
        long hits = 0;
        long trials = 0;
        long deadline = clockMillis.getAsLong() + budgetMillis;
        do {
            if (trial.getAsBoolean()) {
                hits++;
            }
            trials++;
        } while (clockMillis.getAsLong() < deadline);
        return hits / (double) trials;
    }
}
