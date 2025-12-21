package com.hftnexus.system;

import com.hftnexus.model.Order;
import com.hftnexus.engine.ImprovedOrderBook;
import java.util.concurrent.*;

public class SimpleTradingSystem {

    private final ImprovedOrderBook orderBook;
    private final ExecutorService orderSubmitters;
    private final ScheduledExecutorService statsReporter;

    public SimpleTradingSystem() {
        this.orderBook = new ImprovedOrderBook("AAPL");
        this.orderSubmitters = Executors.newFixedThreadPool(10);
        this.statsReporter = Executors.newScheduledThreadPool(1);
    }

    public void start() {
        System.out.println("🚀 Trading System Starting...\n");

        // Start periodic stats reporting
        statsReporter.scheduleAtFixedRate(() -> {
            System.out.println("\n📊 Stats - Orders: " + orderBook.getOrderCount() +
                    ", Best Bid: $" + orderBook.getBestBid() +
                    ", Best Ask: $" + orderBook.getBestAsk());
        }, 2, 2, TimeUnit.SECONDS);

        // Submit orders continuously
        for (int i = 0; i < 50; i++) {
            final int orderId = i;
            orderSubmitters.submit(() -> {
                try {
                    Thread.sleep((long)(Math.random() * 1000));

                    Order order = new Order(
                            orderId,
                            "AAPL",
                            orderId % 2 == 0 ? Order.Side.BUY : Order.Side.SELL,
                            150.0 + (Math.random() * 10),
                            (int)(100 + Math.random() * 900)
                    );

                    orderBook.submitOrder(order);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
    }

    public void shutdown() throws InterruptedException {
        System.out.println("\n🛑 Shutting down trading system...");

        orderSubmitters.shutdown();
        orderSubmitters.awaitTermination(10, TimeUnit.SECONDS);

        Thread.sleep(1000); // Let remaining orders process

        statsReporter.shutdown();
        orderBook.shutdown();

        System.out.println("✅ System shutdown complete");
    }

    public static void main(String[] args) throws Exception {
        SimpleTradingSystem system = new SimpleTradingSystem();

        system.start();

        // Run for 10 seconds
        Thread.sleep(10000);

        system.shutdown();
    }
}