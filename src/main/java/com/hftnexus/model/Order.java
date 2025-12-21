package com.hftnexus.model;

public class Order {
    public enum Side { BUY, SELL }

    private final long orderId;
    private final String symbol;
    private final Side side;
    private final double price;
    private final int quantity;

    public Order(long orderId, String symbol, Side side, double price, int quantity) {
        this.orderId = orderId;
        this.symbol = symbol;
        this.side = side;
        this.price = price;
        this.quantity = quantity;
    }

    // Getters
    public long getOrderId() { return orderId; }
    public String getSymbol() { return symbol; }
    public Side getSide() { return side; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return String.format("Order[%d: %s %s %d@%.2f]",
                orderId, side, symbol, quantity, price);
    }
}