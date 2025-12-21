package com.hftnexus.async;

import java.util.concurrent.*;
import java.util.List;

public class CompletableFutureCheatSheet {

    public static void main(String[] args) throws Exception {
        // 1. CREATE
        demonstrateCreation();

        // 2. TRANSFORM
        demonstrateTransformations();

        // 3. COMBINE
        demonstrateCombinations();

        // 4. WAIT
        demonstrateWaiting();
    }

    static void demonstrateCreation() {
        System.out.println("\n=== CREATION ===");

        // Already completed
        CompletableFuture<String> cf1 = CompletableFuture.completedFuture("Ready!");

        // Run async (no return value)
        CompletableFuture<Void> cf2 = CompletableFuture.runAsync(() -> {
            System.out.println("Running...");
        });

        // Supply async (with return value)
        CompletableFuture<Integer> cf3 = CompletableFuture.supplyAsync(() -> {
            return 42;
        });
    }

    static void demonstrateTransformations() throws Exception {
        System.out.println("\n=== TRANSFORMATIONS ===");

        CompletableFuture<Integer> future = CompletableFuture.supplyAsync(() -> 5);

        // thenApply - Transform result
        CompletableFuture<Integer> doubled = future.thenApply(x -> x * 2);
        System.out.println("thenApply: " + doubled.get());

        // thenAccept - Consume result (no return)
        future.thenAccept(x -> System.out.println("thenAccept: " + x));

        // thenRun - Just run (ignore result)
        future.thenRun(() -> System.out.println("thenRun: Done!"));

        Thread.sleep(100);
    }

    static void demonstrateCombinations() throws Exception {
        System.out.println("\n=== COMBINATIONS ===");

        CompletableFuture<Integer> f1 = CompletableFuture.supplyAsync(() -> 10);
        CompletableFuture<Integer> f2 = CompletableFuture.supplyAsync(() -> 20);

        // thenCombine - Combine two futures
        CompletableFuture<Integer> combined = f1.thenCombine(f2, (a, b) -> a + b);
        System.out.println("thenCombine: " + combined.get());

        // thenCompose - Chain dependent futures (like flatMap)
        CompletableFuture<Integer> composed = CompletableFuture
                .supplyAsync(() -> 5)
                .thenCompose(x -> CompletableFuture.supplyAsync(() -> x * 2));
        System.out.println("thenCompose: " + composed.get());

        // allOf - Wait for all
        CompletableFuture<Void> all = CompletableFuture.allOf(f1, f2);
        all.join();
        System.out.println("allOf: All completed!");

        // anyOf - Wait for any one
        CompletableFuture<Object> any = CompletableFuture.anyOf(
                CompletableFuture.supplyAsync(() -> { sleep(100); return "Fast"; }),
                CompletableFuture.supplyAsync(() -> { sleep(200); return "Slow"; })
        );
        System.out.println("anyOf: " + any.get());
    }

    static void demonstrateWaiting() throws Exception {
        System.out.println("\n=== WAITING ===");

        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
            sleep(1000);
            return "Result";
        });

        // get() - Blocks, throws checked exceptions
        try {
            String result1 = future.get();
            System.out.println("get(): " + result1);
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }

        // join() - Blocks, throws unchecked exceptions
        future = CompletableFuture.supplyAsync(() -> "Result2");
        String result2 = future.join();
        System.out.println("join(): " + result2);

        // getNow() - Non-blocking, returns default if not ready
        future = CompletableFuture.supplyAsync(() -> {
            sleep(1000);
            return "Late";
        });
        String result3 = future.getNow("Default");
        System.out.println("getNow(): " + result3);
    }

    static void sleep(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}