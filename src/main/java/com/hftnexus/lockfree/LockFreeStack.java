package com.hftnexus.lockfree;

import java.util.concurrent.atomic.AtomicReference;

public class LockFreeStack<E> {

    // Node in the stack
    private static class Node<E> {
        final E item;
        Node<E> next;

        Node(E item) {
            this.item = item;
        }
    }

    // Head of stack - only field that changes
    private final AtomicReference<Node<E>> head = new AtomicReference<>();

    /**
     * Push - Lock-free using CAS
     *
     * Algorithm:
     * 1. Create new node
     * 2. Point new node to current head
     * 3. Try to swap head to new node (CAS)
     * 4. If CAS fails, retry (someone else modified head)
     */
    public void push(E item) {
        Node<E> newNode = new Node<>(item);

        while (true) {
            Node<E> currentHead = head.get();
            newNode.next = currentHead;

            // Try to make newNode the new head
            if (head.compareAndSet(currentHead, newNode)) {
                return; // Success!
            }
            // CAS failed - another thread modified head
            // Loop and retry
        }
    }

    /**
     * Pop - Lock-free using CAS
     *
     * Algorithm:
     * 1. Get current head
     * 2. If null, stack is empty
     * 3. Try to swap head to head.next (CAS)
     * 4. If CAS fails, retry
     */
    public E pop() {
        while (true) {
            Node<E> currentHead = head.get();

            if (currentHead == null) {
                return null; // Stack is empty
            }

            Node<E> newHead = currentHead.next;

            // Try to make newHead the new head
            if (head.compareAndSet(currentHead, newHead)) {
                return currentHead.item; // Success!
            }
            // CAS failed - retry
        }
    }

    public boolean isEmpty() {
        return head.get() == null;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Lock-Free Stack ===\n");

        LockFreeStack<Integer> stack = new LockFreeStack<>();

        // Multiple threads pushing
        Thread[] pushers = new Thread[5];
        for (int i = 0; i < 5; i++) {
            final int threadId = i;
            pushers[i] = new Thread(() -> {
                for (int j = 0; j < 10; j++) {
                    int value = threadId * 100 + j;
                    stack.push(value);
                    System.out.println("Pushed: " + value);
                }
            });
            pushers[i].start();
        }

        // Wait for pushers
        for (Thread t : pushers) t.join();

        System.out.println("\n--- Popping all items ---\n");

        // Multiple threads popping
        Thread[] poppers = new Thread[3];
        for (int i = 0; i < 3; i++) {
            poppers[i] = new Thread(() -> {
                Integer value;
                while ((value = stack.pop()) != null) {
                    System.out.println("  Popped: " + value);
                }
            });
            poppers[i].start();
        }

        // Wait for poppers
        for (Thread t : poppers) t.join();

        System.out.println("\n✅ Stack is empty: " + stack.isEmpty());
    }
}