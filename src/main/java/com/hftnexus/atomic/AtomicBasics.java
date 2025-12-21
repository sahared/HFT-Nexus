package com.hftnexus.atomic;

import java.util.concurrent.atomic.*;

public class AtomicBasics {

    public static void main(String[] args) throws Exception {
        demonstrateAtomicInteger();
        demonstrateAtomicLong();
        demonstrateAtomicReference();
        demonstrateCompareAndSet();
    }

    // AtomicInteger - Lock-free counter
    static void demonstrateAtomicInteger() throws Exception {
        System.out.println("\n=== AtomicInteger ===");

        AtomicInteger counter = new AtomicInteger(0);

        // No synchronization needed!
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    counter.incrementAndGet(); // Atomic operation!
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) t.join();

        System.out.println("Counter: " + counter.get());
        System.out.println("Expected: 10000");
        System.out.println("✅ No locks needed!");
    }

    // AtomicLong - For larger numbers
    static void demonstrateAtomicLong() {
        System.out.println("\n=== AtomicLong ===");

        AtomicLong counter = new AtomicLong(0);

        // Various operations
        counter.incrementAndGet();  // ++i
        counter.getAndIncrement();  // i++
        counter.addAndGet(5);       // i += 5
        counter.getAndAdd(10);      // (temp = i; i += 10; return temp)

        System.out.println("Final value: " + counter.get());
    }

    // AtomicReference - For objects
    static void demonstrateAtomicReference() {
        System.out.println("\n=== AtomicReference ===");

        AtomicReference<String> status = new AtomicReference<>("PENDING");

        System.out.println("Initial: " + status.get());

        // Atomic update
        status.set("PROCESSING");
        System.out.println("Updated: " + status.get());

        // Update with function
        status.updateAndGet(s -> s + " -> COMPLETE");
        System.out.println("Final: " + status.get());
    }

    // CompareAndSet - The foundation of lock-free algorithms
    static void demonstrateCompareAndSet() {
        System.out.println("\n=== CompareAndSet (CAS) ===");

        AtomicInteger value = new AtomicInteger(10);

        System.out.println("Initial value: " + value.get());

        // Try to set if value is 10
        boolean success1 = value.compareAndSet(10, 20);
        System.out.println("CAS(10 -> 20): " + success1 + ", value: " + value.get());

        // Try to set if value is 10 (but it's 20 now!)
        boolean success2 = value.compareAndSet(10, 30);
        System.out.println("CAS(10 -> 30): " + success2 + ", value: " + value.get());

        // Try to set if value is 20
        boolean success3 = value.compareAndSet(20, 30);
        System.out.println("CAS(20 -> 30): " + success3 + ", value: " + value.get());
    }
}