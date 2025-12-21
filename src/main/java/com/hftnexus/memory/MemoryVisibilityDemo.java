package com.hftnexus.memory;

public class MemoryVisibilityDemo {

    public static void main(String[] args) throws Exception {
        demonstrateVisibilityProblem();
        demonstrateVolatileSolution();
        demonstrateSynchronizedSolution();
    }

    // Problem: Without volatile, changes may not be visible
    static void demonstrateVisibilityProblem() throws Exception {
        System.out.println("\n=== Visibility Problem (No volatile) ===");

        class SharedFlag {
            private boolean flag = false;  // NOT volatile

            void setFlag() { flag = true; }
            boolean getFlag() { return flag; }
        }

        SharedFlag shared = new SharedFlag();

        Thread reader = new Thread(() -> {
            System.out.println("Reader: Waiting for flag...");
            while (!shared.getFlag()) {
                // Busy wait - may never see the update!
            }
            System.out.println("Reader: Flag is now true!");
        });

        Thread writer = new Thread(() -> {
            try {
                Thread.sleep(1000);
                System.out.println("Writer: Setting flag to true");
                shared.setFlag();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        reader.start();
        writer.start();

        // Give it 3 seconds
        Thread.sleep(3000);

        if (reader.isAlive()) {
            System.out.println("⚠️  Reader still waiting! (visibility problem)");
            reader.interrupt();
        }

        reader.join();
        writer.join();
    }

    // Solution 1: volatile keyword
    static void demonstrateVolatileSolution() throws Exception {
        System.out.println("\n=== Solution: volatile ===");

        class SharedFlag {
            private volatile boolean flag = false;  // volatile!

            void setFlag() { flag = true; }
            boolean getFlag() { return flag; }
        }

        SharedFlag shared = new SharedFlag();

        Thread reader = new Thread(() -> {
            System.out.println("Reader: Waiting for flag...");
            while (!shared.getFlag()) {
                // Now will see the update!
            }
            System.out.println("Reader: Flag is now true!");
        });

        Thread writer = new Thread(() -> {
            try {
                Thread.sleep(1000);
                System.out.println("Writer: Setting flag to true");
                shared.setFlag();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        reader.start();
        writer.start();

        reader.join();
        writer.join();

        System.out.println("✅ Reader saw the update!");
    }

    // Solution 2: synchronized
    static void demonstrateSynchronizedSolution() throws Exception {
        System.out.println("\n=== Solution: synchronized ===");

        class SharedFlag {
            private boolean flag = false;

            synchronized void setFlag() { flag = true; }
            synchronized boolean getFlag() { return flag; }
        }

        SharedFlag shared = new SharedFlag();

        Thread reader = new Thread(() -> {
            System.out.println("Reader: Waiting for flag...");
            while (!shared.getFlag()) {
                try { Thread.sleep(10); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            System.out.println("Reader: Flag is now true!");
        });

        Thread writer = new Thread(() -> {
            try {
                Thread.sleep(1000);
                System.out.println("Writer: Setting flag to true");
                shared.setFlag();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        reader.start();
        writer.start();

        reader.join();
        writer.join();

        System.out.println("✅ synchronized also ensures visibility!");
    }
}