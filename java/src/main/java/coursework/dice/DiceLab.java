package coursework.dice;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runs "roll this die N times and build a histogram" experiments in the background.
 *
 * <p>{@link #submit} returns immediately with an experiment id; poll {@link #isFinished} / {@link #histogram}
 * or block with {@link #await}. The lab can borrow an {@link ExecutorService} (the caller keeps ownership), or
 * create its own bounded pool from a thread limit and a {@link ThreadFactory}; only a pool it created is shut
 * down by {@link #close()}.
 */
public final class DiceLab implements AutoCloseable {

    private final ExecutorService executor;
    private final boolean ownsExecutor;
    private final AtomicInteger nextId = new AtomicInteger();
    private final Map<Integer, Future<Map<Integer, Integer>>> experiments = new ConcurrentHashMap<>();

    /** Uses a caller-supplied executor, which is not shut down by {@link #close()}. */
    public DiceLab(ExecutorService executor) {
        this.executor = executor;
        this.ownsExecutor = false;
    }

    /** Creates a private pool of at most {@code maxThreads} threads built by {@code threadFactory}. */
    public DiceLab(int maxThreads, ThreadFactory threadFactory) {
        this.executor = Executors.newFixedThreadPool(maxThreads, threadFactory);
        this.ownsExecutor = true;
    }

    /** Starts rolling {@code die} {@code rolls} times and returns the experiment id. */
    public int submit(Die die, int rolls) {
        if (rolls < 0) {
            throw new IllegalArgumentException("rolls must be >= 0");
        }
        int id = nextId.incrementAndGet();
        experiments.put(id, executor.submit(() -> {
            Map<Integer, Integer> histogram = new HashMap<>();
            for (int i = 0; i < rolls; i++) {
                histogram.merge(die.roll(), 1, Integer::sum);
            }
            return histogram;
        }));
        return id;
    }

    public boolean isFinished(int id) {
        return experiment(id).isDone();
    }

    /** The histogram (face to count) if the experiment has finished, otherwise empty. */
    public Optional<Map<Integer, Integer>> histogram(int id) {
        Future<Map<Integer, Integer>> future = experiment(id);
        return future.isDone() ? Optional.of(get(future)) : Optional.empty();
    }

    /** Blocks until the experiment has finished and returns its histogram. */
    public Map<Integer, Integer> await(int id) {
        return get(experiment(id));
    }

    @Override
    public void close() {
        if (ownsExecutor) {
            executor.shutdown();
        }
    }

    private Future<Map<Integer, Integer>> experiment(int id) {
        Future<Map<Integer, Integer>> future = experiments.get(id);
        if (future == null) {
            throw new IllegalArgumentException("unknown experiment id " + id);
        }
        return future;
    }

    private static Map<Integer, Integer> get(Future<Map<Integer, Integer>> future) {
        try {
            return Map.copyOf(future.get());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while waiting for experiment", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("experiment failed", e.getCause());
        }
    }
}
