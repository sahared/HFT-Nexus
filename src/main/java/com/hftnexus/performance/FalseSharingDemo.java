package com.hftnexus.performance;

public class FalseSharingDemo {

    // Without padding - False sharing!
    static class CounterNoPadding {
        volatile long value1 = 0;
        volatile long value2 = 0;
        volatile long value3 = 0;
        volatile long value4 = 0;
    }

    // With padding - No false sharing
    static class CounterWithPadding {
        volatile long value1 = 0;
        long p1, p2, p3, p4, p5, p6, p7;  // Padding
        volatile long value2 = 0;
        long p8, p9, p10, p11, p12, p13, p14;
        volatile long value3 = 0;
        long p15, p16, p17, p18, p19, p20, p21;
        volatile long value4 = 0;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== False Sharing Demo ===\n");
        System.out.println("💡 False sharing occurs when:");
        System.out.println("   - Multiple threads access different variables");
        System.out.println("   - Variables are on the same cache line");
        System.out.println("   - Causes unnecessary cache invalidation\n");

        long noPaddingTime = testCounter(new CounterNoPadding(), "No Padding");
        long withPaddingTime = testCounter(new CounterWithPadding(), "With Padding");

        System.out.println("\n📊 Results:");
        System.out.println("No Padding:   " + noPaddingTime + " ms");
        System.out.println("With Padding: " + withPaddingTime + " ms");
        System.out.println("Improvement: " +
                String.format("%.1fx faster!", (double)noPaddingTime / withPaddingTime));
    }

    static long testCounter(Object counter, String name) throws Exception {
        int iterations = 10_000_000;

        Thread t1 = new Thread(() -> {
            if (counter instanceof CounterNoPadding) {
                CounterNoPadding c = (CounterNoPadding) counter;
                for (int i = 0; i < iterations; i++) {
                    c.value1++;
                    c.value2++;
                }
            } else {
                CounterWithPadding c = (CounterWithPadding) counter;
                for (int i = 0; i < iterations; i++) {
                    c.value1++;
                    c.value2++;
                }
            }
        });

        Thread t2 = new Thread(() -> {
            if (counter instanceof CounterNoPadding) {
                CounterNoPadding c = (CounterNoPadding) counter;
                for (int i = 0; i < iterations; i++) {
                    c.value3++;
                    c.value4++;
                }
            } else {
                CounterWithPadding c = (CounterWithPadding) counter;
                for (int i = 0; i < iterations; i++) {
                    c.value3++;
                    c.value4++;
                }
            }
        });

        long start = System.currentTimeMillis();
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        long elapsed = System.currentTimeMillis() - start;

        System.out.println(name + " completed in " + elapsed + " ms");
        return elapsed;
    }
}