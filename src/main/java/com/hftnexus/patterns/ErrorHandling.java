package com.hftnexus.patterns;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ErrorHandling {

    /**
     * Pattern 1: Thread exception handler
     */
    static class ThreadWithExceptionHandler {

        public static void demonstrate() {
            System.out.println("=== Thread Exception Handler ===\n");

            // Set default uncaught exception handler
            Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
                System.err.println("❌ Uncaught exception in " + thread.getName());
                System.err.println("   Error: " + throwable.getMessage());
                // Log to file, send alert, etc.
            });

            // Thread that throws exception
            Thread faultyThread = new Thread(() -> {
                System.out.println("Thread starting...");
                throw new RuntimeException("Something went wrong!");
            }, "FaultyThread");

            faultyThread.start();

            try {
                faultyThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Pattern 2: ExecutorService with error handling
     */
    static class ResilientExecutor {
        private final ExecutorService executor;
        private final AtomicInteger failureCount = new AtomicInteger(0);

        public ResilientExecutor() {
            // Create thread factory with exception handler
            ThreadFactory factory = r -> {
                Thread t = new Thread(r);
                t.setUncaughtExceptionHandler((thread, throwable) -> {
                    System.err.println("❌ Task failed: " + throwable.getMessage());
                    failureCount.incrementAndGet();
                });
                return t;
            };

            this.executor = Executors.newFixedThreadPool(4, factory);
        }

        public void submitTask(Runnable task) {
            // Wrap task with error handling
            executor.submit(() -> {
                try {
                    task.run();
                } catch (Exception e) {
                    System.err.println("❌ Task exception: " + e.getMessage());
                    failureCount.incrementAndGet();
                    // Could implement retry logic here
                }
            });
        }

        public CompletableFuture<String> submitTaskWithRecovery(Callable<String> task) {
            return CompletableFuture.supplyAsync(() -> {
                        try {
                            return task.call();
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }, executor)
                    .exceptionally(ex -> {
                        System.err.println("❌ Task failed: " + ex.getMessage());
                        return "RECOVERED"; // Recovery value
                    });
        }

        public int getFailureCount() {
            return failureCount.get();
        }

        public void shutdown() throws InterruptedException {
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }

        public static void demonstrate() throws Exception {
            System.out.println("\n=== Resilient Executor ===\n");

            ResilientExecutor executor = new ResilientExecutor();

            // Submit tasks that fail
            for (int i = 0; i < 5; i++) {
                final int taskId = i;
                executor.submitTask(() -> {
                    if (taskId % 2 == 0) {
                        throw new RuntimeException("Task " + taskId + " failed");
                    }
                    System.out.println("✅ Task " + taskId + " succeeded");
                });
            }

            Thread.sleep(1000);
            System.out.println("\nFailures: " + executor.getFailureCount());

            // Submit with recovery
            CompletableFuture<String> future = executor.submitTaskWithRecovery(() -> {
                throw new Exception("Intentional failure");
            });

            String result = future.get();
            System.out.println("Result after recovery: " + result);

            executor.shutdown();
        }
    }

    /**
     * Pattern 3: Circuit Breaker
     */
    static class CircuitBreaker {
        private enum State { CLOSED, OPEN, HALF_OPEN }

        private final int failureThreshold;
        private final long timeout;
        private State state = State.CLOSED;
        private int failureCount = 0;
        private long openedTime = 0;

        public CircuitBreaker(int failureThreshold, long timeout) {
            this.failureThreshold = failureThreshold;
            this.timeout = timeout;
        }

        public synchronized <T> T execute(Callable<T> operation) throws Exception {
            if (state == State.OPEN) {
                if (System.currentTimeMillis() - openedTime > timeout) {
                    System.out.println("🔄 Circuit HALF_OPEN");
                    state = State.HALF_OPEN;
                } else {
                    throw new RuntimeException("Circuit is OPEN");
                }
            }

            try {
                T result = operation.call();
                onSuccess();
                return result;
            } catch (Exception e) {
                onFailure();
                throw e;
            }
        }

        private synchronized void onSuccess() {
            failureCount = 0;
            if (state == State.HALF_OPEN) {
                System.out.println("✅ Circuit CLOSED");
                state = State.CLOSED;
            }
        }

        private synchronized void onFailure() {
            failureCount++;
            if (failureCount >= failureThreshold) {
                System.out.println("❌ Circuit OPEN (too many failures)");
                state = State.OPEN;
                openedTime = System.currentTimeMillis();
            }
        }

        public State getState() {
            return state;
        }

        public static void demonstrate() throws Exception {
            System.out.println("\n=== Circuit Breaker ===\n");

            CircuitBreaker breaker = new CircuitBreaker(3, 2000);

            // Simulate service calls
            for (int i = 0; i < 10; i++) {
                final int callId = i;
                try {
                    breaker.execute(() -> {
                        System.out.println("Call " + callId);
                        if (callId < 5) {
                            throw new Exception("Service unavailable");
                        }
                        return "Success";
                    });
                } catch (Exception e) {
                    System.out.println("  Failed: " + e.getMessage());
                }

                Thread.sleep(300);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        ThreadWithExceptionHandler.demonstrate();
        ResilientExecutor.demonstrate();
        CircuitBreaker.demonstrate();
    }
}