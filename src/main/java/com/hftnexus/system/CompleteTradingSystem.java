package com.hftnexus.system;

import com.hftnexus.model.Order;
import com.hftnexus.engine.HighPerformanceOrderBook;
import com.hftnexus.patterns.MetricsCollector;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.*;

/**
 * COMPLETE TRADING SYSTEM
 *
 * Integrates everything you've learned:
 * - Lock-free counters (LongAdder)
 * - Concurrent collections (ConcurrentHashMap)
 * - Thread pools (ExecutorService)
 * - CompletableFuture (async operations)
 * - Graceful shutdown
 * - Monitoring & metrics
 * - Error handling
 */
public class CompleteTradingSystem {

    // Components
    private final Map<String, HighPerformanceOrderBook> orderBooks;
    private final ExecutorService orderExecutor;
    private final ScheduledExecutorService marketDataFeed;
    private final ScheduledExecutorService metricsReporter;

    // State management
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final CountDownLatch shutdownLatch = new CountDownLatch(1);

    // Metrics
    private final MetricsCollector metrics = new MetricsCollector();
    private final LongAdder ordersProcessed = new LongAdder();
    private final LongAdder ordersRejected = new LongAdder();

    public CompleteTradingSystem(List<String> symbols) {
        // Initialize order books
        this.orderBooks = new ConcurrentHashMap<>();
        for (String symbol : symbols) {
            orderBooks.put(symbol, new HighPerformanceOrderBook(symbol));
        }

        // Thread pools
        this.orderExecutor = Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors(),
                createThreadFactory("OrderExecutor")
        );

        this.marketDataFeed = Executors.newScheduledThreadPool(1,
                createThreadFactory("MarketData"));

        this.metricsReporter = Executors.newScheduledThreadPool(1,
                createThreadFactory("Metrics"));
    }

    private ThreadFactory createThreadFactory(String prefix) {
        AtomicInteger counter = new AtomicInteger(0);
        return r -> {
            Thread t = new Thread(r, prefix + "-" + counter.incrementAndGet());
            t.setUncaughtExceptionHandler((thread, throwable) -> {
                System.err.println("❌ Uncaught exception in " + thread.getName());
                System.err.println("   " + throwable.getMessage());
            });
            return t;
        };
    }

    /**
     * Start the trading system
     */
    public void start() {
        if (running.getAndSet(true)) {
            throw new IllegalStateException("System already running");
        }

        System.out.println("🚀 Starting Trading System...\n");

        // Start market data feed
        startMarketDataFeed();

        // Start metrics reporting
        startMetricsReporting();

        System.out.println("✅ Trading System READY\n");
    }

    /**
     * Submit order for processing
     */
    public CompletableFuture<String> submitOrder(Order order) {
        if (!running.get()) {
            return CompletableFuture.completedFuture("System not running");
        }

        long start = System.nanoTime();

        return CompletableFuture
                .supplyAsync(() -> {
                    // Validate
                    if (!validateOrder(order)) {
                        ordersRejected.increment();
                        throw new IllegalArgumentException("Invalid order");
                    }

                    // Get order book
                    HighPerformanceOrderBook book = orderBooks.get(order.getSymbol());
                    if (book == null) {
                        ordersRejected.increment();
                        throw new IllegalArgumentException("Unknown symbol: " + order.getSymbol());
                    }

                    return book;
                }, orderExecutor)
                .thenCompose(book -> book.submitOrder(order))
                .thenApply(result -> {
                    ordersProcessed.increment();
                    long latency = System.nanoTime() - start;
                    metrics.recordRequest("submitOrder", latency, true);
                    return result;
                })
                .exceptionally(ex -> {
                    ordersRejected.increment();
                    long latency = System.nanoTime() - start;
                    metrics.recordRequest("submitOrder", latency, false);
                    return "Order rejected: " + ex.getMessage();
                });
    }

    /**
     * Submit batch of orders
     */
    public CompletableFuture<List<String>> submitOrderBatch(List<Order> orders) {
        List<CompletableFuture<String>> futures = orders.stream()
                .map(this::submitOrder)
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .toList());
    }

    /**
     * Get order book for symbol
     */
    public HighPerformanceOrderBook getOrderBook(String symbol) {
        return orderBooks.get(symbol);
    }

    /**
     * Get system statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("running", running.get());
        stats.put("ordersProcessed", ordersProcessed.sum());
        stats.put("ordersRejected", ordersRejected.sum());
        stats.put("symbols", orderBooks.keySet());

        // Aggregate book stats
        Map<String, Map<String, Object>> bookStats = new HashMap<>();
        orderBooks.forEach((symbol, book) -> {
            bookStats.put(symbol, book.getStatistics());
        });
        stats.put("orderBooks", bookStats);

        // Add metrics
        stats.putAll(metrics.getMetrics());

        return stats;
    }

    /**
     * Start market data feed simulator
     */
    private void startMarketDataFeed() {
        marketDataFeed.scheduleAtFixedRate(() -> {
            // Simulate market data updates
            orderBooks.forEach((symbol, book) -> {
                // Just for demo - would process real market data
            });
        }, 0, 100, TimeUnit.MILLISECONDS);
    }

    /**
     * Start metrics reporting
     */
    private void startMetricsReporting() {
        metricsReporter.scheduleAtFixedRate(() -> {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("📊 TRADING SYSTEM METRICS");
            System.out.println("=".repeat(60));

            Map<String, Object> stats = getStatistics();
            stats.forEach((key, value) -> {
                if (!(value instanceof Map) && !(value instanceof Set)) {
                    System.out.printf("  %-25s: %s%n", key, value);
                }
            });

            System.out.println("=".repeat(60) + "\n");
        }, 5, 5, TimeUnit.SECONDS);
    }

    /**
     * Validate order
     */
    private boolean validateOrder(Order order) {
        return order != null &&
                order.getSymbol() != null &&
                order.getPrice() > 0 &&
                order.getQuantity() > 0;
    }

    /**
     * Graceful shutdown
     */
    public void shutdown() throws InterruptedException {
        if (!running.getAndSet(false)) {
            return; // Already shut down
        }

        System.out.println("\n🛑 Shutting down Trading System...");

        // Stop accepting new orders
        System.out.println("  [1/5] Stopping order submissions...");
        orderExecutor.shutdown();

        // Stop market data
        System.out.println("  [2/5] Stopping market data feed...");
        marketDataFeed.shutdown();
        marketDataFeed.awaitTermination(2, TimeUnit.SECONDS);

        // Wait for pending orders
        System.out.println("  [3/5] Processing pending orders...");
        boolean terminated = orderExecutor.awaitTermination(10, TimeUnit.SECONDS);
        if (!terminated) {
            System.out.println("      Force stopping order executor...");
            orderExecutor.shutdownNow();
        }

        // Stop metrics
        System.out.println("  [4/5] Stopping metrics reporter...");
        metricsReporter.shutdown();
        metricsReporter.awaitTermination(2, TimeUnit.SECONDS);

        // Shutdown order books
        System.out.println("  [5/5] Shutting down order books...");
        for (HighPerformanceOrderBook book : orderBooks.values()) {
            book.shutdown();
        }

        // Final statistics
        System.out.println("\n" + "=".repeat(60));
        System.out.println("📊 FINAL STATISTICS");
        System.out.println("=".repeat(60));
        Map<String, Object> finalStats = getStatistics();
        finalStats.forEach((key, value) -> {
            if (!(value instanceof Map) && !(value instanceof Set)) {
                System.out.printf("  %-25s: %s%n", key, value);
            }
        });
        System.out.println("=".repeat(60));

        shutdownLatch.countDown();
        System.out.println("\n✅ Trading System shut down successfully\n");
    }

    /**
     * Wait for shutdown
     */
    public void awaitShutdown() throws InterruptedException {
        shutdownLatch.await();
    }

    /**
     * Main entry point
     */
    public static void main(String[] args) throws Exception {
        // Create system for 3 symbols
        List<String> symbols = Arrays.asList("AAPL", "GOOGL", "MSFT");
        CompleteTradingSystem system = new CompleteTradingSystem(symbols);

        // Start system
        system.start();

        // Submit orders from multiple threads
        ExecutorService submitters = Executors.newFixedThreadPool(10);

        for (int i = 0; i < 100; i++) {
            final int orderId = i;
            submitters.submit(() -> {
                Order order = new Order(
                        orderId,
                        symbols.get(orderId % 3),
                        orderId % 2 == 0 ? Order.Side.BUY : Order.Side.SELL,
                        150.0 + (Math.random() * 10),
                        (int)(100 + Math.random() * 900)
                );

                system.submitOrder(order)
                        .thenAccept(result -> {
                            if (orderId < 10) {
                                System.out.println("✅ Order " + orderId + ": " + result);
                            }
                        });
            });

            Thread.sleep(50); // Throttle submissions
        }

        submitters.shutdown();
        submitters.awaitTermination(30, TimeUnit.SECONDS);

        // Run for a bit
        System.out.println("\n⏳ System running... (watching for 10 seconds)");
        Thread.sleep(10000);

        // Shutdown
        system.shutdown();
    }
}