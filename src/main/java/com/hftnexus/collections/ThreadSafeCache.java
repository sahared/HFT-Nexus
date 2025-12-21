package com.hftnexus.collections;

import java.util.concurrent.*;
import java.util.function.Function;

public class ThreadSafeCache<K, V> {

    private final ConcurrentHashMap<K, V> cache;
    private final Function<K, V> loader;

    public ThreadSafeCache(Function<K, V> loader) {
        this.cache = new ConcurrentHashMap<>();
        this.loader = loader;
    }

    /**
     * Get value - Load if not present
     * Atomic operation - no race conditions!
     */
    public V get(K key) {
        return cache.computeIfAbsent(key, k -> {
            System.out.println("Loading: " + k);
            return loader.apply(k);
        });
    }

    /**
     * Put value
     */
    public void put(K key, V value) {
        cache.put(key, value);
    }

    /**
     * Remove value
     */
    public V remove(K key) {
        return cache.remove(key);
    }

    /**
     * Update value atomically
     */
    public V update(K key, Function<V, V> updateFn) {
        return cache.compute(key, (k, oldValue) -> {
            if (oldValue == null) {
                return null;
            }
            return updateFn.apply(oldValue);
        });
    }

    /**
     * Get size
     */
    public int size() {
        return cache.size();
    }

    /**
     * Clear cache
     */
    public void clear() {
        cache.clear();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Thread-Safe Cache ===\n");

        // Create cache with loader function
        ThreadSafeCache<String, String> userCache = new ThreadSafeCache<>(userId -> {
            // Simulate database lookup
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "User-" + userId;
        });

        // Multiple threads requesting same keys
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                String userId = "user" + (threadId % 3); // Only 3 unique keys
                String user = userCache.get(userId);
                System.out.println("Thread-" + threadId + " got: " + user);
            });
            threads[i].start();
        }

        for (Thread t : threads) t.join();

        System.out.println("\n✅ Cache size: " + userCache.size());
        System.out.println("💡 Notice: Only 3 loads (one per unique key)!");
    }
}