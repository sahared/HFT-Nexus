package com.hftnexus.pools;

import java.util.concurrent.*;

public class ThreadPoolBasics {

    public static void main(String[] args) throws InterruptedException {
        demonstrateFixedThreadPool();
        demonstrateCachedThreadPool();
        demonstrateSingleThreadExecutor();
    }

    // Type 1: Fixed Thread Pool - Fixed number of threads
    static void demonstrateFixedThreadPool() throws InterruptedException {
        System.out.println("\n=== Fixed Thread Pool ===");

        // Create pool with 3 threads
        ExecutorService executor = Executors.newFixedThreadPool(3);

        // Submit 10 tasks
        for (int i = 1; i <= 10; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("Task " + taskId + " running on: " +
                        Thread.currentThread().getName());
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // Shutdown
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);
        System.out.println("All tasks completed!");
    }

    // Type 2: Cached Thread Pool - Creates threads as needed
    static void demonstrateCachedThreadPool() throws InterruptedException {
        System.out.println("\n=== Cached Thread Pool ===");

        ExecutorService executor = Executors.newCachedThreadPool();

        for (int i = 1; i <= 5; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("Task " + taskId + " on: " +
                        Thread.currentThread().getName());
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
    }

    // Type 3: Single Thread Executor - One thread only
    static void demonstrateSingleThreadExecutor() throws InterruptedException {
        System.out.println("\n=== Single Thread Executor ===");

        ExecutorService executor = Executors.newSingleThreadExecutor();

        for (int i = 1; i <= 5; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("Task " + taskId + " (always same thread: " +
                        Thread.currentThread().getName() + ")");
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
    }
}