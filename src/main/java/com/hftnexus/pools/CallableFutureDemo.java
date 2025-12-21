package com.hftnexus.pools;

import java.util.concurrent.*;
import java.util.*;

public class CallableFutureDemo {

    public static void main(String[] args) throws Exception {
        demonstrateCallable();
        demonstrateMultipleFutures();
    }

    // Callable returns a result (unlike Runnable)
    static void demonstrateCallable() throws Exception {
        System.out.println("\n=== Callable and Future ===");

        ExecutorService executor = Executors.newFixedThreadPool(2);

        // Callable that returns a result
        Callable<Integer> task = () -> {
            System.out.println("Computing in: " + Thread.currentThread().getName());
            Thread.sleep(2000);
            return 42; // Return value!
        };

        // Submit and get Future
        Future<Integer> future = executor.submit(task);

        System.out.println("Task submitted, doing other work...");
        Thread.sleep(500);
        System.out.println("Still waiting for result...");

        // Get result (blocks until ready)
        int result = future.get();
        System.out.println("Got result: " + result);

        executor.shutdown();
    }

    // Multiple tasks with results
    static void demonstrateMultipleFutures() throws Exception {
        System.out.println("\n=== Multiple Futures ===");

        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<Future<Integer>> futures = new ArrayList<>();

        // Submit 5 calculation tasks
        for (int i = 1; i <= 5; i++) {
            final int num = i;
            Callable<Integer> task = () -> {
                Thread.sleep(1000);
                return num * num; // Calculate square
            };

            Future<Integer> future = executor.submit(task);
            futures.add(future);
        }

        System.out.println("All tasks submitted!");

        // Collect all results
        for (int i = 0; i < futures.size(); i++) {
            int result = futures.get(i).get(); // Wait for each
            System.out.println("Result " + (i + 1) + ": " + result);
        }

        executor.shutdown();
    }
}