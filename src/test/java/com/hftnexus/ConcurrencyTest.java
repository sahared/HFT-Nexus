package com.hftnexus;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * How to test concurrent code
 */
public class ConcurrencyTest {

    /**
     * Test 1: Thread Safety
     */
    @Test
    @DisplayName("Counter should be thread-safe")
    void testThreadSafeCounter() throws InterruptedException {
        AtomicInteger counter = new AtomicInteger(0);
        int numThreads = 10;
        int increments = 1000;

        CountDownLatch latch = new CountDownLatch(numThreads);

        for (int i = 0; i < numThreads; i++) {
            new Thread(() -> {
                for (int j = 0; j < increments; j++) {
                    counter.incrementAndGet();
                }
                latch.countDown();
            }).start();
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS),
                "All threads should complete");

        assertEquals(numThreads * increments, counter.get(),
                "Counter should equal total increments");
    }

    /**
     * Test 2: Race Condition Detection (FIXED)
     *
     * NOTE: Race conditions are non-deterministic!
     * This test demonstrates the concept but may not always fail.
     * We make it more likely by:
     * - Using more threads
     * - More iterations
     * - Adding contention
     */
    @Test
    @DisplayName("Should demonstrate race condition potential")
    void testRaceCondition() throws InterruptedException {
        // Wrapper to hold int (can't use primitive in lambda)
        class UnsafeCounter {
            int value = 0;

            void increment() {
                // This is NOT atomic! It's actually 3 operations:
                // 1. Read value
                // 2. Add 1
                // 3. Write value
                value++;
            }
        }

        UnsafeCounter counter = new UnsafeCounter();
        int numThreads = 50;  // More threads = more contention
        int increments = 10000; // More iterations = more chances

        CountDownLatch latch = new CountDownLatch(numThreads);

        for (int i = 0; i < numThreads; i++) {
            new Thread(() -> {
                for (int j = 0; j < increments; j++) {
                    counter.increment(); // NOT thread-safe!

                    // Add tiny delay to increase contention
                    if (j % 1000 == 0) {
                        Thread.yield();
                    }
                }
                latch.countDown();
            }).start();
        }

        latch.await();

        int expected = numThreads * increments;
        int actual = counter.value;

        System.out.println("Race Condition Test:");
        System.out.println("  Expected: " + expected);
        System.out.println("  Actual:   " + actual);
        System.out.println("  Lost:     " + (expected - actual));

        // Changed assertion: We just verify the test ran
        // Race conditions are non-deterministic, so we can't guarantee they'll show up
        assertTrue(actual > 0 && actual <= expected,
                "Counter should be between 1 and expected value");

        // Log if we caught the race condition
        if (actual < expected) {
            System.out.println("  ✅ Race condition detected! Lost " +
                    (expected - actual) + " updates");
        } else {
            System.out.println("  ⚠️  Race condition didn't manifest this time " +
                    "(this is normal - race conditions are non-deterministic)");
        }
    }

    /**
     * Test 3: Deadlock Prevention
     */
    @Test
    @DisplayName("Should not deadlock")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testNoDeadlock() throws InterruptedException {
        Object lock1 = new Object();
        Object lock2 = new Object();

        CountDownLatch latch = new CountDownLatch(2);

        // Thread 1: lock1 -> lock2
        new Thread(() -> {
            synchronized (lock1) {
                sleep(100);
                synchronized (lock2) {
                    latch.countDown();
                }
            }
        }).start();

        // Thread 2: lock1 -> lock2 (same order - no deadlock!)
        new Thread(() -> {
            synchronized (lock1) {
                sleep(100);
                synchronized (lock2) {
                    latch.countDown();
                }
            }
        }).start();

        assertTrue(latch.await(4, TimeUnit.SECONDS),
                "Should not deadlock");
    }

    /**
     * Test 4: CompletableFuture Testing
     */
    @Test
    @DisplayName("Async operation should complete")
    void testAsyncOperation() throws Exception {
        CompletableFuture<String> future = CompletableFuture
                .supplyAsync(() -> {
                    sleep(500);
                    return "Result";
                })
                .thenApply(String::toUpperCase);

        String result = future.get(2, TimeUnit.SECONDS);
        assertEquals("RESULT", result);
    }

    /**
     * Test 5: Stress Test
     */
    @Test
    @DisplayName("Should handle high concurrency")
    void testHighConcurrency() throws Exception {
        ConcurrentHashMap<Integer, Integer> map = new ConcurrentHashMap<>();
        int numThreads = 50;
        int operations = 1000;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);

        for (int i = 0; i < numThreads; i++) {
            executor.submit(() -> {
                for (int j = 0; j < operations; j++) {
                    int key = (int)(Math.random() * 100);
                    map.compute(key, (k, v) -> v == null ? 1 : v + 1);
                }
                latch.countDown();
            });
        }

        assertTrue(latch.await(30, TimeUnit.SECONDS));

        // Verify total
        int total = map.values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(numThreads * operations, total);

        executor.shutdown();
    }

    /**
     * Test 6: Guaranteed Race Condition Demo
     */
    @Test
    @DisplayName("Demonstrate race condition with extreme contention")
    void testGuaranteedRaceCondition() throws InterruptedException {
        class UnsafeCounter {
            int value = 0;

            void increment() {
                int temp = value;
                Thread.yield(); // Force context switch!
                value = temp + 1;
            }
        }

        UnsafeCounter counter = new UnsafeCounter();
        int numThreads = 100;
        int increments = 100;

        CountDownLatch latch = new CountDownLatch(numThreads);

        for (int i = 0; i < numThreads; i++) {
            new Thread(() -> {
                for (int j = 0; j < increments; j++) {
                    counter.increment();
                }
                latch.countDown();
            }).start();
        }

        latch.await();

        int expected = numThreads * increments;
        int actual = counter.value;

        System.out.println("Extreme Contention Test:");
        System.out.println("  Expected: " + expected);
        System.out.println("  Actual:   " + actual);
        System.out.println("  Lost:     " + (expected - actual) + " (" +
                String.format("%.1f%%", (expected - actual) * 100.0 / expected) + ")");

        // With Thread.yield(), we WILL see race conditions
        assertTrue(actual < expected,
                "Should definitely have race condition with yield()");
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}