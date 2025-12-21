package com.hftnexus.basics;

public class ThreadMethods {

    public static void main(String[] args) throws InterruptedException {
        demonstrateSleep();
        demonstrateJoin();
        demonstrateInterrupt();
    }

    // SLEEP - Pauses thread execution
    static void demonstrateSleep() throws InterruptedException {
        System.out.println("\n=== SLEEP Demo ===");
        long start = System.currentTimeMillis();

        Thread.sleep(1000); // Sleep for 1 second

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("Slept for approximately: " + elapsed + "ms");
    }

    // JOIN - Wait for another thread to complete
    static void demonstrateJoin() throws InterruptedException {
        System.out.println("\n=== JOIN Demo ===");

        Thread worker = new Thread(() -> {
            System.out.println("Worker: Starting work...");
            try {
                Thread.sleep(2000);
                System.out.println("Worker: Work completed!");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        worker.start();
        System.out.println("Main: Waiting for worker...");
        worker.join(); // Wait for worker to finish
        System.out.println("Main: Worker finished, continuing...");
    }

    // INTERRUPT - Signal a thread to stop
    static void demonstrateInterrupt() throws InterruptedException {
        System.out.println("\n=== INTERRUPT Demo ===");

        Thread worker = new Thread(() -> {
            try {
                System.out.println("Worker: Starting long task...");
                Thread.sleep(5000); // Try to sleep 5 seconds
                System.out.println("Worker: Task completed!");
            } catch (InterruptedException e) {
                System.out.println("Worker: I was interrupted!");
            }
        });

        worker.start();
        Thread.sleep(1000); // Let it run for 1 second

        System.out.println("Main: Interrupting worker...");
        worker.interrupt();

        worker.join();
        System.out.println("Main: Done");
    }
}