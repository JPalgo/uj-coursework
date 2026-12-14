package coursework.dice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class DiceLabTest {

    @Test
    void histogramCountsEveryRoll() {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try (DiceLab lab = new DiceLab(executor)) {
            AtomicInteger counter = new AtomicInteger();
            int id = lab.submit(() -> counter.getAndIncrement() % 3 + 1, 300);
            assertEquals(Map.of(1, 100, 2, 100, 3, 100), lab.await(id));
            assertTrue(lab.isFinished(id));
            assertEquals(Map.of(1, 100, 2, 100, 3, 100), lab.histogram(id).orElseThrow());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void histogramIsEmptyWhileTheExperimentIsRunning() {
        CountDownLatch release = new CountDownLatch(1);
        try (DiceLab lab = new DiceLab(1, Thread::new)) {
            int id = lab.submit(() -> {
                try {
                    release.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return 6;
            }, 5);
            assertFalse(lab.isFinished(id));
            assertTrue(lab.histogram(id).isEmpty());
            release.countDown();
            assertEquals(Map.of(6, 5), lab.await(id));
        }
    }

    @Test
    void concurrentExperimentsAreIndependent() {
        try (DiceLab lab = new DiceLab(4, Thread::new)) {
            Random random = new Random(3);
            int a = lab.submit(() -> 1, 10_000);
            int b = lab.submit(() -> 2, 5_000);
            int c = lab.submit(() -> random.nextInt(6) + 1, 6_000);
            assertEquals(Map.of(1, 10_000), lab.await(a));
            assertEquals(Map.of(2, 5_000), lab.await(b));
            assertEquals(6_000, lab.await(c).values().stream().mapToInt(Integer::intValue).sum());
        }
    }

    @Test
    void usesTheSuppliedThreadFactory() {
        AtomicInteger created = new AtomicInteger();
        try (DiceLab lab = new DiceLab(2, runnable -> {
            created.incrementAndGet();
            return new Thread(runnable);
        })) {
            lab.await(lab.submit(() -> 1, 1));
        }
        assertTrue(created.get() >= 1);
    }

    @Test
    void failingDieIsReportedOnAwait() {
        try (DiceLab lab = new DiceLab(1, Thread::new)) {
            int id = lab.submit(() -> {
                throw new IllegalArgumentException("broken die");
            }, 1);
            IllegalStateException e = assertThrows(IllegalStateException.class, () -> lab.await(id));
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }

    @Test
    void unknownIdIsRejected() {
        try (DiceLab lab = new DiceLab(1, Thread::new)) {
            assertThrows(IllegalArgumentException.class, () -> lab.isFinished(99));
        }
    }
}
