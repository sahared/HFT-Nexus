package com.hftnexus.atomic;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class LongAdderDemo {

    public static void main(String[] args) throws Exception {
        comparePerformance();
        demonstrateLongAccumulator();
        demonstrateDoubleAdder();
    }

    // Compare AtomicLong vs LongAdder performance
    static void comparePerformance() throws Exception {
        System.out.println("=== Performance Comparison ===\n");

        int numThreads = 20;
        int iterations = 100000;

        // Test AtomicLong
        long atomicTime = testAtomicLong(numThreads, iterations);

        // Test LongAdder
        long adderTime = testLongAdder(numThreads, iterations);

        System.out.println("\n📊 Results:");
        System.out.println("AtomicLong: " + atomicTime + " ms");
        System.out.println("LongAdder:  " + adderTime + " ms");
        System.out.println("LongAdder is " +
                String.format("%.1fx", (double)atomicTime / adderTime) + " faster!");

        System.out.println("\n💡 Why? LongAdder uses striping:");
        System.out.println("   - Multiple internal counters");
        System.out.println("   - Less contention");
        System.out.println("   - Sums on demand");
    }

    static long testAtomicLong(int numThreads, int iterations) throws Exception {
        AtomicLong counter = new AtomicLong(0);
        CountDownLatch latch = new CountDownLatch(numThreads);

        long start = System.currentTimeMillis();

        for (int i = 0; i < numThreads; i++) {
            new Thread(() -> {
                for (int j = 0; j < iterations; j++) {
                    counter.incrementAndGet();
                }
                latch.countDown();
            }).start();
        }

        latch.await();
        long elapsed = System.currentTimeMillis() - start;

        System.out.println("AtomicLong count: " + counter.get());
        return elapsed;
    }

    static long testLongAdder(int numThreads, int iterations) throws Exception {
        LongAdder counter = new LongAdder();
        CountDownLatch latch = new CountDownLatch(numThreads);

        long start = System.currentTimeMillis();

        for (int i = 0; i < numThreads; i++) {
            new Thread(() -> {
                for (int j = 0; j < iterations; j++) {
                    counter.increment(); // Much faster under contention!
                }
                latch.countDown();
            }).start();
        }

        latch.await();
        long elapsed = System.currentTimeMillis() - start;

        System.out.println("LongAdder count:  " + counter.sum());
        return elapsed;
    }

    // LongAccumulator - Custom aggregation function
    static void demonstrateLongAccumulator() {
        System.out.println("\n=== LongAccumulator ===");

        // Accumulator for MAX value
        LongAccumulator max = new LongAccumulator(Long::max, Long.MIN_VALUE);

        // Multiple threads updating
        for (int i = 0; i < 5; i++) {
            final int value = (int)(Math.random() * 100);
            new Thread(() -> {
                max.accumulate(value);
                System.out.println("Updated with: " + value);
            }).start();
        }

        sleep(500);
        System.out.println("Maximum value: " + max.get());

        // Accumulator for MIN value
        LongAccumulator min = new LongAccumulator(Long::min, Long.MAX_VALUE);
        min.accumulate(50);
        min.accumulate(30);
        min.accumulate(70);
        System.out.println("Minimum value: " + min.get());
    }

    // DoubleAdder - For floating point
    static void demonstrateDoubleAdder() {
        System.out.println("\n=== DoubleAdder ===");

        DoubleAdder sum = new DoubleAdder();

        // Add prices
        sum.add(150.50);
        sum.add(200.25);
        sum.add(175.75);

        System.out.println("Total: $" + sum.sum());

        // DoubleAccumulator - Custom function
        DoubleAccumulator avg = new DoubleAccumulator(
                (x, y) -> (x + y) / 2.0,  // Average function
                0.0
        );

        avg.accumulate(100.0);
        avg.accumulate(200.0);
        System.out.println("Average: " + avg.get());
    }

    static void sleep(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}