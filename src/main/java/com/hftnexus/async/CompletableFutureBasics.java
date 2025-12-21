package com.hftnexus.async;

import java.util.concurrent.*;

public class CompletableFutureBasics {

    public static void main(String[] args) throws Exception {
        demonstrateBasicUsage();
        demonstrateChaining();
        demonstrateExceptionHandling();
        demonstrateCombining();
    }

    // Basic usage - Run async task
    static void demonstrateBasicUsage() throws Exception {
        System.out.println("\n=== Basic CompletableFuture ===");

        // Run async computation
        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
            System.out.println("Running in: " + Thread.currentThread().getName());
            sleep(1000);
            return "Hello from async!";
        });

        System.out.println("Main thread continues...");

        // Get result (blocks here)
        String result = future.get();
        System.out.println("Result: " + result);
    }

    // Chaining operations with thenApply, thenAccept, thenRun
    static void demonstrateChaining() throws Exception {
        System.out.println("\n=== Chaining Operations ===");

        CompletableFuture<String> future = CompletableFuture
                .supplyAsync(() -> {
                    System.out.println("Step 1: Fetch user ID");
                    sleep(500);
                    return "user123";
                })
                .thenApply(userId -> {
                    System.out.println("Step 2: Fetch user data for: " + userId);
                    sleep(500);
                    return "User[id=" + userId + ", name=Alice]";
                })
                .thenApply(userData -> {
                    System.out.println("Step 3: Transform data");
                    return userData.toUpperCase();
                });

        System.out.println("Final result: " + future.get());
    }

    // Exception handling
    static void demonstrateExceptionHandling() throws Exception {
        System.out.println("\n=== Exception Handling ===");

        CompletableFuture<String> future = CompletableFuture
                .supplyAsync(() -> {
                    System.out.println("Processing...");
                    if (Math.random() > 0.5) {
                        throw new RuntimeException("Random failure!");
                    }
                    return "Success";
                })
                .exceptionally(ex -> {
                    System.out.println("Caught exception: " + ex.getMessage());
                    return "Recovered value";
                });

        System.out.println("Result: " + future.get());
    }

    // Combining multiple futures
    static void demonstrateCombining() throws Exception {
        System.out.println("\n=== Combining Futures ===");

        CompletableFuture<Integer> future1 = CompletableFuture.supplyAsync(() -> {
            sleep(500);
            System.out.println("Future 1 done");
            return 10;
        });

        CompletableFuture<Integer> future2 = CompletableFuture.supplyAsync(() -> {
            sleep(700);
            System.out.println("Future 2 done");
            return 20;
        });

        CompletableFuture<Integer> combined = future1.thenCombine(future2, (a, b) -> {
            System.out.println("Combining results");
            return a + b;
        });

        System.out.println("Combined result: " + combined.get());
    }

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}