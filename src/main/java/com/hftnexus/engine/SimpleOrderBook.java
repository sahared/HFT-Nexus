package com.hftnexus.engine;

import com.hftnexus.model.Order;
import java.util.*;

public class SimpleOrderBook {
    private final String symbol;
    private final List<Order> buyOrders = new ArrayList<>();
    private final List<Order> sellOrders = new ArrayList<>();

    public SimpleOrderBook(String symbol) {
        this.symbol = symbol;
    }

    // Add order - make it synchronized!
    public synchronized void addOrder(Order order) {
        if (order.getSide() == Order.Side.BUY) {
            buyOrders.add(order);
            System.out.println("✅ Added BUY order: " + order);
        } else {
            sellOrders.add(order);
            System.out.println("✅ Added SELL order: " + order);
        }
    }

    // Get best prices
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

    public synchronized int getOrderCount() {
        return buyOrders.size() + sellOrders.size();
    }

    // Main test
    public static void main(String[] args) throws InterruptedException {
        SimpleOrderBook book = new SimpleOrderBook("AAPL");

        // Create orders from multiple threads
        Thread[] threads = new Thread[10];

        for (int i = 0; i < 10; i++) {
            final int orderId = i;
            threads[i] = new Thread(() -> {
                Order order = new Order(
                        orderId,
                        "AAPL",
                        orderId % 2 == 0 ? Order.Side.BUY : Order.Side.SELL,
                        150.0 + orderId,
                        100
                );
                book.addOrder(order);
            });
            threads[i].start();
        }

        // Wait for all
        for (Thread t : threads) t.join();

        System.out.println("\n📊 Order Book Summary:");
        System.out.println("Total orders: " + book.getOrderCount());
        System.out.println("Best Bid: $" + book.getBestBid());
        System.out.println("Best Ask: $" + book.getBestAsk());
    }
}