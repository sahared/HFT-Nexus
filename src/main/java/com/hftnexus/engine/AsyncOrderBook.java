package com.hftnexus.engine;

import com.hftnexus.model.Order;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.*;

public class AsyncOrderBook {

    private final String symbol;
    private final List<Order> buyOrders = new ArrayList<>();
    private final List<Order> sellOrders = new ArrayList<>();
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final AtomicLong orderCount = new AtomicLong(0);

    public AsyncOrderBook(String symbol) {
        this.symbol = symbol;
    }

    // Async order submission
    public CompletableFuture<String> submitOrderAsync(Order order) {
        return CompletableFuture
                .supplyAsync(() -> validateOrder(order))
                .thenApply(valid -> {
                    if (!valid) throw new IllegalArgumentException("Invalid order");
                    return order;
                })
                .thenApply(this::addOrder)
                .thenApply(o -> "Order " + o.getOrderId() + " added successfully")
                .exceptionally(ex -> "Order rejected: " + ex.getMessage());
    }

    private boolean validateOrder(Order order) {
        try {
            Thread.sleep(50); // Simulate validation
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return order.getQuantity() > 0 && order.getPrice() > 0;
    }

    private Order addOrder(Order order) {
        rwLock.writeLock().lock();
        try {
            if (order.getSide() == Order.Side.BUY) {
                buyOrders.add(order);
            } else {
                sellOrders.add(order);
            }
            orderCount.incrementAndGet();
            return order;
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public double getBestBid() {
        rwLock.readLock().lock();
        try {
            return buyOrders.stream()
                    .mapToDouble(Order::getPrice)
                    .max()
                    .orElse(0.0);
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public double getBestAsk() {
        rwLock.readLock().lock();
        try {
            return sellOrders.stream()
                    .mapToDouble(Order::getPrice)
                    .min()
                    .orElse(Double.MAX_VALUE);
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public long getOrderCount() {
        return orderCount.get();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Async Order Book ===\n");

        AsyncOrderBook book = new AsyncOrderBook("AAPL");

        // Submit 20 orders asynchronously
        List<CompletableFuture<String>> futures = new ArrayList<>();

        for (int i = 0; i < 20; i++) {
            Order order = new Order(
                    i,
                    "AAPL",
                    i % 2 == 0 ? Order.Side.BUY : Order.Side.SELL,
                    150.0 + i,
                    100
            );

            CompletableFuture<String> future = book.submitOrderAsync(order);
            futures.add(future);

            future.thenAccept(result -> System.out.println("✅ " + result));
        }

        // Wait for all
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        System.out.println("\n📊 Final State:");
        System.out.println("Total orders: " + book.getOrderCount());
        System.out.println("Best bid: $" + book.getBestBid());
        System.out.println("Best ask: $" + book.getBestAsk());
    }
}