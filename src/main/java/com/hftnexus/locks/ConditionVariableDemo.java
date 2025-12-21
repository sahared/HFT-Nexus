package com.hftnexus.locks;

import java.util.concurrent.locks.*;
import java.util.*;

public class ConditionVariableDemo {

    // Producer-Consumer with Condition variables
    static class BoundedBuffer<T> {
        private final Queue<T> queue = new LinkedList<>();
        private final int capacity;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition notFull = lock.newCondition();
        private final Condition notEmpty = lock.newCondition();

        public BoundedBuffer(int capacity) {
            this.capacity = capacity;
        }

        public void put(T item) throws InterruptedException {
            lock.lock();
            try {
                // Wait while full
                while (queue.size() == capacity) {
                    System.out.println("Buffer full, producer waiting...");
                    notFull.await(); // Like wait(), but for this condition
                }

                queue.add(item);
                System.out.println("Produced: " + item + " (size: " + queue.size() + ")");

                notEmpty.signal(); // Wake up one consumer

            } finally {
                lock.unlock();
            }
        }

        public T take() throws InterruptedException {
            lock.lock();
            try {
                // Wait while empty
                while (queue.isEmpty()) {
                    System.out.println("Buffer empty, consumer waiting...");
                    notEmpty.await();
                }

                T item = queue.remove();
                System.out.println("  Consumed: " + item + " (size: " + queue.size() + ")");

                notFull.signal(); // Wake up one producer

                return item;

            } finally {
                lock.unlock();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        BoundedBuffer<Integer> buffer = new BoundedBuffer<>(5);

        // Producer
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 10; i++) {
                    buffer.put(i);
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Producer");

        // Consumer (slower)
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 10; i++) {
                    buffer.take();
                    Thread.sleep(150);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Consumer");

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        System.out.println("\n✅ Done!");
    }
}