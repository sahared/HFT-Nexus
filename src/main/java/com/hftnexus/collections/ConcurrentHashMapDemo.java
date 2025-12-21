package com.hftnexus.collections;

import java.util.*;
import java.util.concurrent.*;

public class ConcurrentHashMapDemo {

    public static void main(String[] args) throws Exception {
        demonstrateBasicOperations();
        demonstrateAtomicOperations();
        demonstrateComputeMethods();
        demonstrateBulkOperations();
        compareSynchronizedVsConcurrent();
    }

    // Basic thread-safe operations
    static void demonstrateBasicOperations() {
        System.out.println("\n=== Basic Operations ===");

        ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();

        // Thread-safe put/get
        map.put("AAPL", 150);
        map.put("GOOGL", 2800);
        map.put("MSFT", 380);

        System.out.println("Map size: " + map.size());
        System.out.println("AAPL: $" + map.get("AAPL"));

        // Thread-safe iteration
        map.forEach((key, value) -> {
            System.out.println(key + " = $" + value);
        });
    }

    // Atomic operations - No race conditions!
    static void demonstrateAtomicOperations() throws Exception {
        System.out.println("\n=== Atomic Operations ===");

        ConcurrentHashMap<String, Integer> inventory = new ConcurrentHashMap<>();
        inventory.put("Widget", 100);

        // putIfAbsent - Only adds if key doesn't exist
        Integer old1 = inventory.putIfAbsent("Widget", 200);
        System.out.println("putIfAbsent returned: " + old1 + " (didn't change)");

        Integer old2 = inventory.putIfAbsent("Gadget", 50);
        System.out.println("putIfAbsent returned: " + old2 + " (added new)");

        // replace - Only replaces if key exists
        boolean replaced = inventory.replace("Widget", 100, 90);
        System.out.println("replace success: " + replaced);

        System.out.println("Final inventory: " + inventory);
    }

    // compute methods - Powerful atomic updates
    static void demonstrateComputeMethods() throws Exception {
        System.out.println("\n=== Compute Methods ===");

        ConcurrentHashMap<String, Integer> stocks = new ConcurrentHashMap<>();
        stocks.put("AAPL", 150);

        // compute - Update based on current value
        stocks.compute("AAPL", (key, value) -> {
            System.out.println("Computing for " + key + ", current: " + value);
            return value == null ? 0 : value + 10;
        });

        // computeIfAbsent - Initialize if absent
        stocks.computeIfAbsent("GOOGL", key -> {
            System.out.println("Initializing " + key);
            return 2800;
        });

        // computeIfPresent - Update if present
        stocks.computeIfPresent("MSFT", (key, value) -> {
            System.out.println("Updating " + key);
            return value + 5;
        });

        // merge - Combine values
        stocks.merge("AAPL", 5, (oldVal, newVal) -> {
            System.out.println("Merging AAPL: " + oldVal + " + " + newVal);
            return oldVal + newVal;
        });

        System.out.println("Final stocks: " + stocks);
    }

    // Bulk operations - Parallel processing
    static void demonstrateBulkOperations() {
        System.out.println("\n=== Bulk Operations ===");

        ConcurrentHashMap<String, Integer> prices = new ConcurrentHashMap<>();
        prices.put("AAPL", 150);
        prices.put("GOOGL", 2800);
        prices.put("MSFT", 380);
        prices.put("TSLA", 250);

        // forEach - Process all entries
        prices.forEach((key, value) -> {
            System.out.println(key + ": $" + value);
        });

        // search - Find first match
        String highPriceStock = prices.search(1, (key, value) -> {
            return value > 1000 ? key : null;
        });
        System.out.println("\nStock over $1000: " + highPriceStock);

        // reduce - Aggregate values
        Integer totalValue = prices.reduce(1,
                (key, value) -> value,  // Transform
                Integer::sum            // Combine
        );
        System.out.println("Total value: $" + totalValue);
    }

    // Performance comparison
    static void compareSynchronizedVsConcurrent() throws Exception {
        System.out.println("\n=== Performance Comparison ===");

        int numThreads = 10;
        int operations = 10000;

        // Test synchronized map
        long syncTime = testMap(
                Collections.synchronizedMap(new HashMap<>()),
                numThreads,
                operations,
                "Synchronized"
        );

        // Test ConcurrentHashMap
        long concurrentTime = testMap(
                new ConcurrentHashMap<>(),
                numThreads,
                operations,
                "Concurrent"
        );

        System.out.println("\n📊 Results:");
        System.out.println("Synchronized: " + syncTime + " ms");
        System.out.println("Concurrent:   " + concurrentTime + " ms");
        System.out.println("ConcurrentHashMap is " +
                String.format("%.1fx", (double)syncTime / concurrentTime) + " faster!");
    }

    static long testMap(Map<Integer, Integer> map, int numThreads,
                        int operations, String name) throws Exception {
        CountDownLatch latch = new CountDownLatch(numThreads);

        long start = System.currentTimeMillis();

        for (int i = 0; i < numThreads; i++) {
            new Thread(() -> {
                for (int j = 0; j < operations; j++) {
                    int key = (int)(Math.random() * 100);
                    map.put(key, j);
                    map.get(key);
                }
                latch.countDown();
            }).start();
        }

        latch.await();
        long elapsed = System.currentTimeMillis() - start;

        System.out.println(name + " map size: " + map.size());
        return elapsed;
    }
}