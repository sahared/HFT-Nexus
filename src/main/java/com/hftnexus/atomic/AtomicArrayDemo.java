package com.hftnexus.atomic;

import java.util.concurrent.atomic.*;

public class AtomicArrayDemo {

    public static void main(String[] args) throws Exception {
        demonstrateAtomicIntegerArray();
        demonstrateAtomicReferenceArray();
        buildAtomicPriceBook();
    }

    // AtomicIntegerArray
    static void demonstrateAtomicIntegerArray() throws Exception {
        System.out.println("=== AtomicIntegerArray ===\n");

        AtomicIntegerArray prices = new AtomicIntegerArray(5);

        // Initialize
        for (int i = 0; i < 5; i++) {
            prices.set(i, 100 + i * 10);
        }

        System.out.println("Initial prices:");
        printArray(prices);

        // Multiple threads updating different indices
        Thread[] threads = new Thread[5];
        for (int i = 0; i < 5; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    prices.incrementAndGet(index); // Atomic increment at index!
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) t.join();

        System.out.println("\nAfter updates:");
        printArray(prices);
    }

    static void printArray(AtomicIntegerArray arr) {
        for (int i = 0; i < arr.length(); i++) {
            System.out.print(arr.get(i) + " ");
        }
        System.out.println();
    }

    // AtomicReferenceArray - Array of objects
    static void demonstrateAtomicReferenceArray() throws Exception {
        System.out.println("\n=== AtomicReferenceArray ===\n");

        AtomicReferenceArray<String> statuses = new AtomicReferenceArray<>(3);

        // Initialize
        statuses.set(0, "PENDING");
        statuses.set(1, "PENDING");
        statuses.set(2, "PENDING");

        System.out.println("Initial: " +
                statuses.get(0) + ", " +
                statuses.get(1) + ", " +
                statuses.get(2));

        // Update atomically
        statuses.compareAndSet(0, "PENDING", "PROCESSING");
        statuses.compareAndSet(1, "PENDING", "COMPLETED");

        System.out.println("Updated: " +
                statuses.get(0) + ", " +
                statuses.get(1) + ", " +
                statuses.get(2));
    }

    // Real-world example: Atomic price book
    static void buildAtomicPriceBook() throws Exception {
        System.out.println("\n=== Atomic Price Book ===\n");

        // 10 price levels
        AtomicIntegerArray prices = new AtomicIntegerArray(10);
        AtomicIntegerArray volumes = new AtomicIntegerArray(10);

        // Initialize price levels
        for (int i = 0; i < 10; i++) {
            prices.set(i, 150 + i);
            volumes.set(i, 0);
        }

        // Multiple traders updating volumes
        Thread[] traders = new Thread[20];
        for (int i = 0; i < 20; i++) {
            traders[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    int level = (int)(Math.random() * 10);
                    int quantity = (int)(Math.random() * 100);
                    volumes.addAndGet(level, quantity);
                }
            });
            traders[i].start();
        }

        for (Thread t : traders) t.join();

        System.out.println("Price Book:");
        for (int i = 0; i < 10; i++) {
            System.out.printf("$%d: %d shares%n", prices.get(i), volumes.get(i));
        }
    }
}