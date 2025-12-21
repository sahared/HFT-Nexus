package com.hftnexus.locks;

import java.util.concurrent.locks.*;
import java.util.*;

public class ReadWriteLockDemo {

    static class SharedCache {
        private final Map<String, String> cache = new HashMap<>();
        private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
        private final Lock readLock = rwLock.readLock();
        private final Lock writeLock = rwLock.writeLock();

        // Multiple readers can access simultaneously
        public String get(String key) {
            readLock.lock();
            try {
                System.out.println(Thread.currentThread().getName() +
                        " reading (readers allowed: multiple)");
                sleep(100);
                return cache.get(key);
            } finally {
                readLock.unlock();
            }
        }

        // Only one writer, blocks all readers
        public void put(String key, String value) {
            writeLock.lock();
            try {
                System.out.println(Thread.currentThread().getName() +
                        " writing (exclusive access)");
                sleep(200);
                cache.put(key, value);
            } finally {
                writeLock.unlock();
            }
        }

        public int size() {
            readLock.lock();
            try {
                return cache.size();
            } finally {
                readLock.unlock();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        SharedCache cache = new SharedCache();

        // Initial data
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        System.out.println("\n=== Starting concurrent access ===\n");

        // 5 Reader threads
        for (int i = 1; i <= 5; i++) {
            new Thread(() -> {
                for (int j = 0; j < 3; j++) {
                    String value = cache.get("key1");
                    sleep(50);
                }
            }, "Reader-" + i).start();
        }

        // 2 Writer threads
        for (int i = 1; i <= 2; i++) {
            final int writerId = i;
            new Thread(() -> {
                cache.put("key" + writerId, "updated-" + writerId);
            }, "Writer-" + i).start();
        }

        Thread.sleep(3000);
        System.out.println("\n✅ Cache size: " + cache.size());
    }

    static void sleep(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}