package com.hftnexus.basics;

public class RaceConditionDemo {

    // Shared variable (DANGER!)
    private static int counter = 0;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Race Condition Demo ===");

        // Create 10 threads that each increment counter 1000 times
        Thread[] threads = new Thread[10];

        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    counter++; // NOT THREAD-SAFE!
                }
            });
            threads[i].start();
        }

        // Wait for all threads to finish
        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("Expected counter: 10000");
        System.out.println("Actual counter: " + counter);
        System.out.println("Lost updates: " + (10000 - counter));
    }
}