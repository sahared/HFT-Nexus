package com.hftnexus.patterns;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class GracefulShutdown {

    /**
     * Pattern 1: Simple flag-based shutdown
     */
    static class SimpleWorker {
        private final AtomicBoolean running = new AtomicBoolean(true);
        private final Thread workerThread;

        public SimpleWorker() {
            this.workerThread = new Thread(this::work, "SimpleWorker");
        }

        public void start() {
            workerThread.start();
        }

        private void work() {
            System.out.println("Worker started");

            while (running.get()) {
                try {
                    // Do work
                    System.out.println("Working...");
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    System.out.println("Worker interrupted, shutting down...");
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            System.out.println("Worker stopped cleanly");
        }

        public void shutdown() throws InterruptedException {
            System.out.println("Initiating shutdown...");
            running.set(false);
            workerThread.interrupt();
            workerThread.join(5000); // Wait up to 5 seconds

            if (workerThread.isAlive()) {
                System.out.println("⚠️  Worker didn't stop gracefully");
            } else {
                System.out.println("✅ Worker stopped gracefully");
            }
        }
    }

    /**
     * Pattern 2: ExecutorService shutdown
     */
    static class ServiceWithExecutor {
        private final ExecutorService executor;
        private final ScheduledExecutorService scheduler;

        public ServiceWithExecutor() {
            this.executor = Executors.newFixedThreadPool(4);
            this.scheduler = Executors.newScheduledThreadPool(1);
        }

        public void start() {
            // Submit some work
            for (int i = 0; i < 10; i++) {
                final int taskId = i;
                executor.submit(() -> {
                    System.out.println("Task " + taskId + " executing");
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        System.out.println("Task " + taskId + " interrupted");
                        Thread.currentThread().interrupt();
                    }
                });
            }

            // Schedule periodic task
            scheduler.scheduleAtFixedRate(() -> {
                System.out.println("Heartbeat");
            }, 0, 1, TimeUnit.SECONDS);
        }

        public void shutdown() throws InterruptedException {
            System.out.println("\n=== Shutting down service ===");

            // Phase 1: Stop accepting new tasks
            System.out.println("1. Stopping new task submissions...");
            executor.shutdown();
            scheduler.shutdown();

            // Phase 2: Wait for existing tasks
            System.out.println("2. Waiting for tasks to complete...");
            boolean executorTerminated = executor.awaitTermination(5, TimeUnit.SECONDS);
            boolean schedulerTerminated = scheduler.awaitTermination(2, TimeUnit.SECONDS);

            // Phase 3: Force shutdown if needed
            if (!executorTerminated) {
                System.out.println("3. Force stopping executor...");
                executor.shutdownNow();
                executor.awaitTermination(2, TimeUnit.SECONDS);
            }

            if (!schedulerTerminated) {
                System.out.println("3. Force stopping scheduler...");
                scheduler.shutdownNow();
            }

            System.out.println("✅ Service shutdown complete");
        }
    }

    /**
     * Pattern 3: Multi-component shutdown with ordering
     */
    static class ComplexSystem {
        private final ServiceWithExecutor service1;
        private final ServiceWithExecutor service2;
        private final SimpleWorker worker;

        public ComplexSystem() {
            this.service1 = new ServiceWithExecutor();
            this.service2 = new ServiceWithExecutor();
            this.worker = new SimpleWorker();
        }

        public void start() {
            System.out.println("=== Starting Complex System ===\n");
            service1.start();
            service2.start();
            worker.start();
        }

        public void shutdown() throws InterruptedException {
            System.out.println("\n=== Complex System Shutdown ===");

            // Shutdown in reverse order of startup
            // This ensures dependencies are handled correctly

            System.out.println("\n[1/3] Shutting down worker...");
            worker.shutdown();

            System.out.println("\n[2/3] Shutting down service2...");
            service2.shutdown();

            System.out.println("\n[3/3] Shutting down service1...");
            service1.shutdown();

            System.out.println("\n✅ All components shut down");
        }
    }

    public static void main(String[] args) throws Exception {
        // Test simple worker
        System.out.println("=== Test 1: Simple Worker ===");
        SimpleWorker worker = new SimpleWorker();
        worker.start();
        Thread.sleep(3000);
        worker.shutdown();

        Thread.sleep(2000);

        // Test complex system
        ComplexSystem system = new ComplexSystem();
        system.start();
        Thread.sleep(5000);
        system.shutdown();
    }
}