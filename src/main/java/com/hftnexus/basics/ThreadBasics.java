package com.hftnexus.basics;

public class ThreadBasics {

    public static void main(String[] args) {
        System.out.println("=== Thread Basics Demo ===");
        System.out.println("Main thread: " + Thread.currentThread().getName());

        // Method 1: Extend Thread class
        Thread thread1 = new MyThread("Worker-1");
        thread1.start();

        // Method 2: Implement Runnable
        Thread thread2 = new Thread(new MyRunnable(), "Worker-2");
        thread2.start();

        // Method 3: Lambda (Java 8+)
        Thread thread3 = new Thread(() -> {
            System.out.println("Lambda thread: " + Thread.currentThread().getName());
        }, "Worker-3");
        thread3.start();

        System.out.println("Main thread finishing...");
    }
}

// Method 1: Extend Thread
class MyThread extends Thread {
    public MyThread(String name) {
        super(name);
    }

    @Override
    public void run() {
        System.out.println("MyThread running: " + getName());
    }
}

// Method 2: Implement Runnable
class MyRunnable implements Runnable {
    @Override
    public void run() {
        System.out.println("MyRunnable running: " + Thread.currentThread().getName());
    }
}