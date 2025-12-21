package com.hftnexus.sync;

public class SynchronizedCounter {

    private int counter = 0;

    // Method 1: Synchronized method
    public synchronized void increment() {
        counter++;
    }

    // Method 2: Synchronized block (more fine-grained)
    public void incrementBlock() {
        synchronized(this) {
            counter++;
        }
    }

    public synchronized int getCounter() {
        return counter;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Synchronized Counter Demo ===");

        SynchronizedCounter counter = new SynchronizedCounter();
        Thread[] threads = new Thread[10];

        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    counter.increment(); // NOW THREAD-SAFE!
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("Expected: 10000");
        System.out.println("Actual: " + counter.getCounter());
        System.out.println("✅ Success: " + (counter.getCounter() == 10000));
    }
}