package com.hftnexus.engine;

import com.hftnexus.model.Order;
import java.util.*;
import java.util.concurrent.*;

public class ImprovedOrderBook {
    private final String symbol;
    private final List<Order> buyOrders = new ArrayList<>();
    private final List<Order> sellOrders = new ArrayList<>();
    private final ExecutorService executor;
    private final BlockingQueue<Order> orderQueue;

    public ImprovedOrderBook(String symbol) {
        this.symbol = symbol;
        this.executor = Executors.newSingleThreadExecutor();
        this.orderQueue = new LinkedBlockingQueue<>();

        // Start order processor
        startOrderProcessor();
    }

    // Submit order (non-blocking!)
    public void submitOrder(Order order) {
        try {
            orderQueue.put(order);
            System.out.println("📥 Order submitted: " + order.getOrderId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Process orders in background
    private void startOrderProcessor() {
        executor.submit(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Order order = orderQueue.take();
                    processOrder(order);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    private synchronized void processOrder(Order order) {
        if (order.getSide() == Order.Side.BUY) {
            buyOrders.add(order);
        } else {
            sellOrders.add(order);
        }
        System.out.println("✅ Order processed: " + order.getOrderId() +
                " (Total: " + getOrderCount() + ")");
    }

    public synchronized int getOrderCount() {
        return buyOrders.size() + sellOrders.size();
    }

    public synchronized double getBestBid() {
        return buyOrders.stream()
                .mapToDouble(Order::getPrice)
                .max()
                .orElse(0.0);
    }

    public synchronized double getBestAsk() {
        return sellOrders.stream()
                .mapToDouble(Order::getPrice)
                .min()
                .orElse(Double.MAX_VALUE);
    }

    public void shutdown() throws InterruptedException {
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
    }

    // Test it!
    public static void main(String[] args) throws Exception {
        ImprovedOrderBook book = new ImprovedOrderBook("AAPL");

        // Submit 20 orders from multiple threads
        ExecutorService submitters = Executors.newFixedThreadPool(5);

        for (int i = 0; i < 20; i++) {
            final int orderId = i;
            submitters.submit(() -> {
                Order order = new Order(
                        orderId,
                        "AAPL",
                        orderId % 2 == 0 ? Order.Side.BUY : Order.Side.SELL,
                        150.0 + orderId,
                        100
                );
                book.submitOrder(order);
            });
        }

        submitters.shutdown();
        submitters.awaitTermination(10, TimeUnit.SECONDS);

        // Give processor time to finish
        Thread.sleep(2000);

        System.out.println("\n📊 Final Results:");
        System.out.println("Total Orders: " + book.getOrderCount());
        System.out.println("Best Bid: $" + book.getBestBid());
        System.out.println("Best Ask: $" + book.getBestAsk());

        book.shutdown();
    }
}