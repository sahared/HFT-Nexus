package com.hftnexus.engine;

import com.hftnexus.model.Order;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.*;

public class HighPerformanceOrderBook {

    private final String symbol;

    // Lock-free counters
    private final LongAdder orderCount = new LongAdder();
    private final LongAdder matchCount = new LongAdder();

    // Thread-safe collections
    private final ConcurrentHashMap<Long, Order> orders = new ConcurrentHashMap<>();
    private final ConcurrentSkipListMap<Double, Queue<Order>> buyBook =
            new ConcurrentSkipListMap<>(Comparator.reverseOrder());
    private final ConcurrentSkipListMap<Double, Queue<Order>> sellBook =
            new ConcurrentSkipListMap<>();

    // Async processing
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    public HighPerformanceOrderBook(String symbol) {
        this.symbol = symbol;
    }

    /**
     * Submit order asynchronously
     */
    public CompletableFuture<String> submitOrder(Order order) {
        return CompletableFuture
                .supplyAsync(() -> {
                    // Add to orders map
                    orders.put(order.getOrderId(), order);
                    orderCount.increment();

                    // Add to appropriate book
                    ConcurrentSkipListMap<Double, Queue<Order>> book =
                            order.getSide() == Order.Side.BUY ? buyBook : sellBook;

                    book.computeIfAbsent(order.getPrice(),
                            k -> new ConcurrentLinkedQueue<>()).add(order);

                    return order;
                }, executor)
                .thenApply(o -> {
                    // Try to match
                    tryMatch();
                    return "Order " + o.getOrderId() + " accepted";
                })
                .exceptionally(ex -> "Order rejected: " + ex.getMessage());
    }

    /**
     * Try to match orders
     */
    private void tryMatch() {
        if (buyBook.isEmpty() || sellBook.isEmpty()) {
            return;
        }

        Double bestBid = buyBook.firstKey();
        Double bestAsk = sellBook.firstKey();

        if (bestBid >= bestAsk) {
            matchCount.increment();
            System.out.println("💰 Match! Bid: $" + bestBid + ", Ask: $" + bestAsk);
        }
    }

    /**
     * Get best bid atomically
     */
    public Double getBestBid() {
        return buyBook.isEmpty() ? null : buyBook.firstKey();
    }

    /**
     * Get best ask atomically
     */
    public Double getBestAsk() {
        return sellBook.isEmpty() ? null : sellBook.firstKey();
    }

    /**
     * Get statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new ConcurrentHashMap<>();
        stats.put("symbol", symbol);
        stats.put("orderCount", orderCount.sum());
        stats.put("matchCount", matchCount.sum());
        stats.put("buyLevels", buyBook.size());
        stats.put("sellLevels", sellBook.size());
        stats.put("bestBid", getBestBid());
        stats.put("bestAsk", getBestAsk());
        return stats;
    }

    /**
     * Shutdown
     */
    public void shutdown() throws InterruptedException {
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== High-Performance Order Book ===\n");

        HighPerformanceOrderBook book = new HighPerformanceOrderBook("AAPL");

        // Submit 100 orders concurrently
        List<CompletableFuture<String>> futures = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            Order order = new Order(
                    i,
                    "AAPL",
                    i % 2 == 0 ? Order.Side.BUY : Order.Side.SELL,
                    150.0 + (Math.random() * 10 - 5),
                    (int)(100 + Math.random() * 900)
            );

            CompletableFuture<String> future = book.submitOrder(order);
            futures.add(future);
        }

        // Wait for all
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        // Display statistics
        System.out.println("\n📊 Statistics:");
        book.getStatistics().forEach((key, value) ->
                System.out.println("  " + key + ": " + value));

        book.shutdown();
    }
}