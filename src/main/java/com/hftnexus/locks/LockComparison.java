package com.hftnexus.locks;

import java.util.concurrent.locks.*;

public class LockComparison {

    static class Counter {
        private int count = 0;

        // Strategy 1: synchronized
        public synchronized void incrementSync() {
            count++;
        }

        // Strategy 2: ReentrantLock
        private final ReentrantLock lock = new ReentrantLock();
        public void incrementLock() {
            lock.lock();
            try {
                count++;
            } finally {
                lock.unlock();
            }
        }

        public int getCount() {
            return count;
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Comparing Lock Strategies ===\n");

        // Test synchronized
        long syncTime = testStrategy("synchronized", Counter::incrementSync);

        // Test ReentrantLock
        long lockTime = testStrategy("ReentrantLock", Counter::incrementLock);

        System.out.println("\n=== Results ===");
        System.out.println("synchronized: " + syncTime + " ms");
        System.out.println("ReentrantLock: " + lockTime + " ms");

        System.out.println("\n💡 Use synchronized for simplicity");
        System.out.println("💡 Use ReentrantLock when you need:");
        System.out.println("   - tryLock() with timeout");
        System.out.println("   - lockInterruptibly()");
        System.out.println("   - Multiple conditions");
        System.out.println("   - Fair locking");
    }

    interface IncrementStrategy {
        void increment(Counter counter);
    }

    static long testStrategy(String name, IncrementStrategy strategy) throws Exception {
        Counter counter = new Counter();
        int numThreads = 10;
        int iterations = 10000;

        Thread[] threads = new Thread[numThreads];
        long start = System.currentTimeMillis();

        for (int i = 0; i < numThreads; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < iterations; j++) {
                    strategy.increment(counter);
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }

        long elapsed = System.currentTimeMillis() - start;

        System.out.println(name + ": " + counter.getCount() +
                " (expected: " + (numThreads * iterations) + ")");

        return elapsed;
    }
}