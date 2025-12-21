package com.hftnexus.model;

public class BankAccount {
    private double balance;
    private final String accountId;

    public BankAccount(String accountId, double initialBalance) {
        this.accountId = accountId;
        this.balance = initialBalance;
    }

    // Synchronized deposit
    public synchronized void deposit(double amount) {
        if (amount > 0) {
            double oldBalance = balance;
            balance += amount;
            System.out.printf("[%s] Deposit: $%.2f (%.2f -> %.2f)%n",
                    Thread.currentThread().getName(), amount, oldBalance, balance);
        }
    }

    // Synchronized withdrawal
    public synchronized boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            double oldBalance = balance;
            balance -= amount;
            System.out.printf("[%s] Withdraw: $%.2f (%.2f -> %.2f)%n",
                    Thread.currentThread().getName(), amount, oldBalance, balance);
            return true;
        }
        return false;
    }

    public synchronized double getBalance() {
        return balance;
    }

    public String getAccountId() {
        return accountId;
    }
}