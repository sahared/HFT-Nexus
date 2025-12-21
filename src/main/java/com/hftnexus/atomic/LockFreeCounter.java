package com.hftnexus.atomic;

import java.util.concurrent.atomic.AtomicLong;

public class LockFreeCounter {

    static class Counter {
        private final AtomicLong count = new AtomicLong(0);

        public void increment() {
            count.incrementAndGet();
        }

        public void add(long delta) {
            // Retry loop using CAS
            while (true) {
                long current = count.get();
                long next = current + delta;
                if (count.compareAndSet(current, next)) {
                    return; // Success!
                }
                // CAS failed, retry
            }
        }

        public long get() {
            return count.get();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Lock-Free Counter ===\n");

        Counter counter = new Counter();

        // 20 threads incrementing
        Thread[] threads = new Thread[20];
        long start = System.currentTimeMillis();

        for (int i = 0; i < 20; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10000; j++) {
                    counter.increment();
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) t.join();

        long elapsed = System.currentTimeMillis() - start;

        System.out.println("Final count: " + counter.get());
        System.out.println("Expected: 200000");
        System.out.println("Time: " + elapsed + " ms");
        System.out.println("✅ No locks, no blocking!");
    }
}