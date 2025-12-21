package com.hftnexus.locks;

import java.util.concurrent.*;
import java.util.concurrent.locks.*;

public class ReentrantLockBasics {

    public static void main(String[] args) throws Exception {
        demonstrateBasicLocking();
        demonstrateTryLock();
        demonstrateLockInterruptibly();
        demonstrateFairness();
    }

    // Basic lock/unlock pattern
    static void demonstrateBasicLocking() {
        System.out.println("\n=== Basic Locking ===");

        ReentrantLock lock = new ReentrantLock();
        int[] counter = {0};

        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                lock.lock();  // Acquire lock
                try {
                    counter[0]++;
                } finally {
                    lock.unlock();  // ALWAYS unlock in finally!
                }
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Counter: " + counter[0]);
        System.out.println("Expected: 2000");
    }

    // tryLock - Non-blocking attempt
    static void demonstrateTryLock() throws Exception {
        System.out.println("\n=== tryLock() ===");

        ReentrantLock lock = new ReentrantLock();

        // Thread 1 holds lock
        Thread t1 = new Thread(() -> {
            lock.lock();
            try {
                System.out.println("Thread 1: Got lock, holding for 2 seconds...");
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                System.out.println("Thread 1: Releasing lock");
                lock.unlock();
            }
        });

        // Thread 2 tries to acquire
        Thread t2 = new Thread(() -> {
            try {
                Thread.sleep(500); // Let thread 1 acquire first

                System.out.println("Thread 2: Trying to acquire lock...");

                // Try for 1 second
                boolean acquired = lock.tryLock(1, TimeUnit.SECONDS);

                if (acquired) {
                    try {
                        System.out.println("Thread 2: Got lock!");
                    } finally {
                        lock.unlock();
                    }
                } else {
                    System.out.println("Thread 2: Couldn't get lock, moving on!");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        t1.start();
        t2.start();

        t1.join();
        t2.join();
    }

    // lockInterruptibly - Can be interrupted while waiting
    static void demonstrateLockInterruptibly() throws Exception {
        System.out.println("\n=== lockInterruptibly() ===");

        ReentrantLock lock = new ReentrantLock();

        Thread worker = new Thread(() -> {
            lock.lock();
            try {
                System.out.println("Worker: Holding lock...");
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        });

        Thread waiter = new Thread(() -> {
            try {
                Thread.sleep(500);
                System.out.println("Waiter: Trying to acquire lock (interruptibly)...");
                lock.lockInterruptibly();
                try {
                    System.out.println("Waiter: Got lock!");
                } finally {
                    lock.unlock();
                }
            } catch (InterruptedException e) {
                System.out.println("Waiter: Interrupted while waiting!");
            }
        });

        worker.start();
        waiter.start();

        Thread.sleep(1000);
        System.out.println("Main: Interrupting waiter...");
        waiter.interrupt();

        worker.join();
        waiter.join();
    }

    // Fair vs Unfair locks
    static void demonstrateFairness() throws Exception {
        System.out.println("\n=== Fair vs Unfair ===");

        // Unfair lock (default) - faster but may starve threads
        ReentrantLock unfairLock = new ReentrantLock(false);

        // Fair lock - guarantees FIFO order
        ReentrantLock fairLock = new ReentrantLock(true);

        System.out.println("Unfair lock (may allow barging)");
        System.out.println("Fair lock (strict FIFO ordering)");

        testLock(fairLock, "Fair");
    }

    static void testLock(ReentrantLock lock, String name) throws Exception {
        for (int i = 1; i <= 3; i++) {
            final int threadId = i;
            new Thread(() -> {
                lock.lock();
                try {
                    System.out.println(name + " - Thread " + threadId + " acquired lock");
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    lock.unlock();
                }
            }).start();
        }

        Thread.sleep(1000);
    }
}