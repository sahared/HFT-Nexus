package com.hftnexus.patterns;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.*;

public class Monitoring {

    /**
     * Comprehensive metrics collector
     */
    static class MetricsCollector {
        private final LongAdder totalRequests = new LongAdder();
        private final LongAdder successfulRequests = new LongAdder();
        private final LongAdder failedRequests = new LongAdder();
        private final LongAdder totalLatencyNanos = new LongAdder();

        private final ConcurrentHashMap<String, LongAdder> operationCounts =
                new ConcurrentHashMap<>();

        private final AtomicLong maxLatencyNanos = new AtomicLong(0);
        private final AtomicLong minLatencyNanos = new AtomicLong(Long.MAX_VALUE);

        public void recordRequest(String operation, long latencyNanos, boolean success) {
            totalRequests.increment();

            if (success) {
                successfulRequests.increment();
            } else {
                failedRequests.increment();
            }

            totalLatencyNanos.add(latencyNanos);

            // Update min/max
            updateMin(minLatencyNanos, latencyNanos);
            updateMax(maxLatencyNanos, latencyNanos);

            // Count by operation
            operationCounts.computeIfAbsent(operation, k -> new LongAdder())
                    .increment();
        }

        private void updateMin(AtomicLong min, long value) {
            long current;
            while ((current = min.get()) > value) {
                if (min.compareAndSet(current, value)) {
                    break;
                }
            }
        }

        private void updateMax(AtomicLong max, long value) {
            long current;
            while ((current = max.get()) < value) {
                if (max.compareAndSet(current, value)) {
                    break;
                }
            }
        }

        public Map<String, Object> getMetrics() {
            Map<String, Object> metrics = new HashMap<>();

            long total = totalRequests.sum();
            long successful = successfulRequests.sum();
            long failed = failedRequests.sum();
            long totalLatency = totalLatencyNanos.sum();

            metrics.put("totalRequests", total);
            metrics.put("successfulRequests", successful);
            metrics.put("failedRequests", failed);
            metrics.put("successRate", total > 0 ? (double)successful / total * 100 : 0);
            metrics.put("avgLatencyMicros", total > 0 ? totalLatency / total / 1000 : 0);
            metrics.put("maxLatencyMicros", maxLatencyNanos.get() / 1000);
            metrics.put("minLatencyMicros",
                    minLatencyNanos.get() == Long.MAX_VALUE ? 0 : minLatencyNanos.get() / 1000);

            // Operation breakdown
            Map<String, Long> opCounts = new HashMap<>();
            operationCounts.forEach((op, count) -> opCounts.put(op, count.sum()));
            metrics.put("operationCounts", opCounts);

            return metrics;
        }

        public void reset() {
            totalRequests.reset();
            successfulRequests.reset();
            failedRequests.reset();
            totalLatencyNanos.reset();
            maxLatencyNanos.set(0);
            minLatencyNanos.set(Long.MAX_VALUE);
            operationCounts.clear();
        }
    }

    /**
     * Monitored service example
     */
    static class MonitoredOrderService {
        private final MetricsCollector metrics = new MetricsCollector();
        private final ExecutorService executor = Executors.newFixedThreadPool(4);
        private final ScheduledExecutorService reporter =
                Executors.newScheduledThreadPool(1);

        public void start() {
            // Start periodic metrics reporting
            reporter.scheduleAtFixedRate(() -> {
                System.out.println("\n📊 === METRICS REPORT ===");
                Map<String, Object> m = metrics.getMetrics();
                m.forEach((key, value) -> {
                    System.out.println("  " + key + ": " + value);
                });
                System.out.println("========================\n");
            }, 2, 2, TimeUnit.SECONDS);
        }

        public CompletableFuture<String> processOrder(int orderId) {
            return CompletableFuture.supplyAsync(() -> {
                long start = System.nanoTime();
                boolean success = false;

                try {
                    // Simulate order processing
                    Thread.sleep((long)(Math.random() * 100));

                    // Random failures
                    if (Math.random() < 0.1) {
                        throw new RuntimeException("Order processing failed");
                    }

                    success = true;
                    return "Order " + orderId + " processed";

                } catch (Exception e) {
                    return "Order " + orderId + " failed: " + e.getMessage();
                } finally {
                    long latency = System.nanoTime() - start;
                    metrics.recordRequest("processOrder", latency, success);
                }
            }, executor);
        }

        public void shutdown() throws InterruptedException {
            reporter.shutdown();
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);

            // Final metrics report
            System.out.println("\n📊 === FINAL METRICS ===");
            Map<String, Object> m = metrics.getMetrics();
            m.forEach((key, value) -> {
                System.out.println("  " + key + ": " + value);
            });
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Monitoring Demo ===\n");

        MonitoredOrderService service = new MonitoredOrderService();
        service.start();

        // Submit 100 orders
        List<CompletableFuture<String>> futures = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            futures.add(service.processOrder(i));
        }

        // Wait for all
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        Thread.sleep(3000); // Let final report print

        service.shutdown();
    }
}