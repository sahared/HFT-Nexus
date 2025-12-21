package com.hftnexus.model;

public class BankAccountTest {

    public static void main(String[] args) throws InterruptedException {
        BankAccount account = new BankAccount("ACC-001", 1000.0);

        // 5 threads depositing $100 each
        Thread[] depositors = new Thread[5];
        for (int i = 0; i < 5; i++) {
            depositors[i] = new Thread(() -> {
                account.deposit(100.0);
            }, "Depositor-" + (i + 1));
            depositors[i].start();
        }

        // 3 threads withdrawing $50 each
        Thread[] withdrawers = new Thread[3];
        for (int i = 0; i < 3; i++) {
            withdrawers[i] = new Thread(() -> {
                account.withdraw(50.0);
            }, "Withdrawer-" + (i + 1));
            withdrawers[i].start();
        }

        // Wait for all
        for (Thread t : depositors) t.join();
        for (Thread t : withdrawers) t.join();

        System.out.println("\nFinal balance: $" + account.getBalance());
        System.out.println("Expected: $1350 (1000 + 500 - 150)");
    }
}