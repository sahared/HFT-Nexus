package com.hftnexus.async;

import com.hftnexus.model.Order;
import java.util.concurrent.*;

public class AsyncOrderProcessor {

    // Simulate async operations
    static CompletableFuture<Boolean> validateOrder(Order order) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("1. Validating order: " + order.getOrderId());
            sleep(500);
            return order.getQuantity() > 0 && order.getPrice() > 0;
        });
    }

    static CompletableFuture<Boolean> checkRiskLimits(Order order) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("2. Checking risk limits: " + order.getOrderId());
            sleep(300);
            return order.getQuantity() <= 1000; // Max 1000 shares
        });
    }

    static CompletableFuture<String> executeOrder(Order order) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("3. Executing order: " + order.getOrderId());
            sleep(700);
            return "FILLED-" + order.getOrderId();
        });
    }

    static CompletableFuture<Void> sendConfirmation(String executionId) {
        return CompletableFuture.runAsync(() -> {
            System.out.println("4. Sending confirmation: " + executionId);
            sleep(200);
        });
    }

    // Complete async pipeline
    public static CompletableFuture<String> processOrder(Order order) {
        System.out.println("\n=== Processing Order " + order.getOrderId() + " ===");

        return validateOrder(order)
                .thenCompose(valid -> {
                    if (!valid) {
                        return CompletableFuture.failedFuture(
                                new IllegalArgumentException("Invalid order"));
                    }
                    return checkRiskLimits(order);
                })
                .thenCompose(withinLimits -> {
                    if (!withinLimits) {
                        return CompletableFuture.failedFuture(
                                new IllegalStateException("Exceeds risk limits"));
                    }
                    return executeOrder(order);
                })
                .thenCompose(executionId -> {
                    return sendConfirmation(executionId)
                            .thenApply(v -> executionId);
                })
                .exceptionally(ex -> {
                    System.out.println("❌ Order failed: " + ex.getMessage());
                    return "REJECTED-" + order.getOrderId();
                });
    }

    public static void main(String[] args) throws Exception {
        // Test order 1 - Valid
        Order order1 = new Order(1, "AAPL", Order.Side.BUY, 150.0, 100);
        CompletableFuture<String> result1 = processOrder(order1);

        // Test order 2 - Too large
        Order order2 = new Order(2, "GOOGL", Order.Side.BUY, 2800.0, 5000);
        CompletableFuture<String> result2 = processOrder(order2);

        // Wait for both
        CompletableFuture.allOf(result1, result2).join();

        System.out.println("\n=== Results ===");
        System.out.println("Order 1: " + result1.get());
        System.out.println("Order 2: " + result2.get());
    }

    static void sleep(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}