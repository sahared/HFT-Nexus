package com.hftnexus.basics;

public class ThreadLifecycle {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Thread Lifecycle Demo ===\n");

        Thread thread = new Thread(() -> {
            System.out.println("Thread starting...");
            try {
                Thread.sleep(2000); // Sleep for 2 seconds
                System.out.println("Thread finishing...");
            } catch (InterruptedException e) {
                System.out.println("Thread interrupted!");
            }
        }, "LifecycleThread");

        // State 1: NEW
        System.out.println("State after creation: " + thread.getState());

        // Start the thread
        thread.start();

        // State 2: RUNNABLE
        System.out.println("State after start: " + thread.getState());

        // Wait a bit
        Thread.sleep(100);

        // State 3: TIMED_WAITING (because of sleep)
        System.out.println("State during sleep: " + thread.getState());

        // Wait for thread to finish
        thread.join();

        // State 4: TERMINATED
        System.out.println("State after completion: " + thread.getState());
    }
}