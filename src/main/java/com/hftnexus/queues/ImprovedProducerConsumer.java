package com.hftnexus.queues;

import java.util.concurrent.*;

public class ImprovedProducerConsumer {

    public static void main(String[] args) throws InterruptedException {
        // Shared queue between producer and consumer
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(10);

        // Producer: Creates items
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 20; i++) {
                    queue.put(i); // Automatically waits if full!
                    System.out.println("Produced: " + i + " (queue: " + queue.size() + ")");
                    Thread.sleep(100); // Simulate work
                }
                queue.put(-1); // Poison pill to signal end
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Producer");

        // Consumer: Processes items
        Thread consumer = new Thread(() -> {
            try {
                while (true) {
                    int item = queue.take(); // Automatically waits if empty!

                    if (item == -1) { // Poison pill
                        System.out.println("Consumer: Received stop signal");
                        break;
                    }

                    System.out.println("  Consumed: " + item + " (queue: " + queue.size() + ")");
                    Thread.sleep(150); // Consumer is slower
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Consumer");

        // Start both
        producer.start();
        consumer.start();

        // Wait for both to finish
        producer.join();
        consumer.join();

        System.out.println("\n✅ All done! Queue is empty: " + queue.isEmpty());
    }
}