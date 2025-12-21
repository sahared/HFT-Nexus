package com.hftnexus.marketdata;

import java.util.concurrent.*;
import java.util.Random;

public class MarketDataFeed {

    static class MarketTick {
        final String symbol;
        final double price;
        final long timestamp;

        MarketTick(String symbol, double price) {
            this.symbol = symbol;
            this.price = price;
            this.timestamp = System.currentTimeMillis();
        }

        @Override
        public String toString() {
            return String.format("%s: $%.2f", symbol, price);
        }
    }

    private final BlockingQueue<MarketTick> tickQueue;
    private final ScheduledExecutorService feedGenerator;
    private final ExecutorService tickProcessor;
    private final Random random = new Random();
    private volatile boolean running = true;

    public MarketDataFeed() {
        this.tickQueue = new LinkedBlockingQueue<>(1000);
        this.feedGenerator = Executors.newScheduledThreadPool(1);
        this.tickProcessor = Executors.newFixedThreadPool(3);
    }

    public void start() {
        // Generate ticks every 100ms
        feedGenerator.scheduleAtFixedRate(() -> {
            if (running) {
                generateTick("AAPL", 150.0);
                generateTick("GOOGL", 2800.0);
                generateTick("MSFT", 380.0);
            }
        }, 0, 100, TimeUnit.MILLISECONDS);

        // Start 3 processors
        for (int i = 1; i <= 3; i++) {
            final int processorId = i;
            tickProcessor.submit(() -> processTicks(processorId));
        }

        System.out.println("📡 Market data feed started!");
    }

    private void generateTick(String symbol, double basePrice) {
        try {
            // Add some random variation
            double variation = (random.nextDouble() - 0.5) * 5;
            double price = basePrice + variation;

            MarketTick tick = new MarketTick(symbol, price);
            tickQueue.put(tick);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void processTicks(int processorId) {
        while (running) {
            try {
                MarketTick tick = tickQueue.poll(1, TimeUnit.SECONDS);
                if (tick != null) {
                    System.out.println("Processor-" + processorId + " got: " + tick);
                    // Simulate processing
                    Thread.sleep(50);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void shutdown() throws InterruptedException {
        System.out.println("\n🛑 Shutting down feed...");
        running = false;

        feedGenerator.shutdown();
        feedGenerator.awaitTermination(2, TimeUnit.SECONDS);

        tickProcessor.shutdown();
        tickProcessor.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("✅ Feed stopped. Remaining ticks: " + tickQueue.size());
    }

    public static void main(String[] args) throws Exception {
        MarketDataFeed feed = new MarketDataFeed();

        feed.start();

        // Run for 5 seconds
        Thread.sleep(5000);

        feed.shutdown();
    }
}