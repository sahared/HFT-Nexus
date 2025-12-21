package com.hftnexus.sync;

import java.util.LinkedList;
import java.util.Queue;

public class SimpleProducerConsumer {

    static class SharedQueue {
        private final Queue<Integer> queue = new LinkedList<>();
        private final int capacity;

        public SharedQueue(int capacity) {
            this.capacity = capacity;
        }

        // Producer adds items
        public synchronized void produce(int item) throws InterruptedException {
            // Wait if queue is full
            while (queue.size() == capacity) {
                System.out.println("Queue full, producer waiting...");
                wait(); // Release lock and wait
            }

            queue.add(item);
            System.out.println("Produced: " + item + " (size: " + queue.size() + ")");

            notifyAll(); // Wake up consumers
        }

        // Consumer removes items
        public synchronized int consume() throws InterruptedException {
            // Wait if queue is empty
            while (queue.isEmpty()) {
                System.out.println("Queue empty, consumer waiting...");
                wait(); // Release lock and wait
            }

            int item = queue.remove();
            System.out.println("Consumed: " + item + " (size: " + queue.size() + ")");

            notifyAll(); // Wake up producers
            return item;
        }
    }

    public static void main(String[] args) {
        SharedQueue sharedQueue = new SharedQueue(5);

        // Producer thread
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 10; i++) {
                    sharedQueue.produce(i);
                    Thread.sleep(100); // Simulate work
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Producer");

        // Consumer thread
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 10; i++) {
                    sharedQueue.consume();
                    Thread.sleep(150); // Consumer is slower
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Consumer");

        producer.start();
        consumer.start();

        try {
            producer.join();
            consumer.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("✅ Done!");
    }
}