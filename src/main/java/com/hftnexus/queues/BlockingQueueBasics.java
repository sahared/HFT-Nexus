package com.hftnexus.queues;

import java.util.concurrent.*;

public class BlockingQueueBasics {

    public static void main(String[] args) throws InterruptedException {
        demonstrateArrayBlockingQueue();
        demonstrateLinkedBlockingQueue();
        demonstratePriorityBlockingQueue();
    }

    // Type 1: ArrayBlockingQueue - Fixed size, array-backed
    static void demonstrateArrayBlockingQueue() throws InterruptedException {
        System.out.println("\n=== ArrayBlockingQueue ===");

        // Create queue with capacity 5
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(5);

        // Add elements
        queue.put(1); // Blocks if full
        queue.put(2);
        queue.put(3);

        System.out.println("Added 3 items");
        System.out.println("Queue size: " + queue.size());

        // Remove elements
        int item1 = queue.take(); // Blocks if empty
        int item2 = queue.take();

        System.out.println("Removed: " + item1 + ", " + item2);
        System.out.println("Remaining: " + queue.size());
    }

    // Type 2: LinkedBlockingQueue - Optionally bounded
    static void demonstrateLinkedBlockingQueue() throws InterruptedException {
        System.out.println("\n=== LinkedBlockingQueue ===");

        // Can be unbounded or bounded
        BlockingQueue<String> queue = new LinkedBlockingQueue<>(10);

        queue.put("Apple");
        queue.put("Banana");
        queue.put("Cherry");

        System.out.println("Items in queue: " + queue.size());

        String fruit = queue.take();
        System.out.println("Got: " + fruit);
    }

    // Type 3: PriorityBlockingQueue - Ordered by priority
    static void demonstratePriorityBlockingQueue() throws InterruptedException {
        System.out.println("\n=== PriorityBlockingQueue ===");

        // Natural ordering (lowest first)
        BlockingQueue<Integer> queue = new PriorityBlockingQueue<>();

        // Add in random order
        queue.put(5);
        queue.put(1);
        queue.put(3);
        queue.put(2);
        queue.put(4);

        System.out.println("Added: 5, 1, 3, 2, 4");
        System.out.print("Taking in order: ");

        // Come out in sorted order!
        while (!queue.isEmpty()) {
            System.out.print(queue.take() + " ");
        }
        System.out.println();
    }
}