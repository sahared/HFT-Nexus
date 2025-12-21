package com.hftnexus.lockfree;

import java.util.concurrent.atomic.AtomicReference;

public class LockFreeQueue<E> {

    private static class Node<E> {
        final E item;
        final AtomicReference<Node<E>> next;

        Node(E item) {
            this.item = item;
            this.next = new AtomicReference<>();
        }
    }

    private final AtomicReference<Node<E>> head;
    private final AtomicReference<Node<E>> tail;

    public LockFreeQueue() {
        // Dummy node
        Node<E> dummy = new Node<>(null);
        head = new AtomicReference<>(dummy);
        tail = new AtomicReference<>(dummy);
    }

    /**
     * Enqueue - Add to tail
     *
     * Algorithm:
     * 1. Create new node
     * 2. Loop:
     *    - Get tail
     *    - Get tail.next
     *    - If tail is still the tail:
     *      - If tail.next is null:
     *        - Try to link new node (CAS)
     *        - Try to swing tail forward (CAS)
     *      - Else: help move tail forward
     */
    public void enqueue(E item) {
        Node<E> newNode = new Node<>(item);

        while (true) {
            Node<E> currentTail = tail.get();
            Node<E> tailNext = currentTail.next.get();

            // Check if tail is still consistent
            if (currentTail == tail.get()) {
                if (tailNext == null) {
                    // Tail is at the end, try to link new node
                    if (currentTail.next.compareAndSet(null, newNode)) {
                        // Success! Try to swing tail forward
                        tail.compareAndSet(currentTail, newNode);
                        return;
                    }
                } else {
                    // Tail is falling behind, help move it forward
                    tail.compareAndSet(currentTail, tailNext);
                }
            }
        }
    }

    /**
     * Dequeue - Remove from head
     *
     * Algorithm:
     * 1. Loop:
     *    - Get head, tail, and head.next
     *    - If head is still consistent:
     *      - If head == tail (queue empty or tail falling behind):
     *        - If head.next is null: return null (empty)
     *        - Else: help move tail forward
     *      - Else:
     *        - Get value from head.next
     *        - Try to swing head forward (CAS)
     */
    public E dequeue() {
        while (true) {
            Node<E> currentHead = head.get();
            Node<E> currentTail = tail.get();
            Node<E> headNext = currentHead.next.get();

            // Check if head is still consistent
            if (currentHead == head.get()) {
                if (currentHead == currentTail) {
                    // Queue is empty or tail is falling behind
                    if (headNext == null) {
                        return null; // Queue is empty
                    }
                    // Tail is falling behind, help move it
                    tail.compareAndSet(currentTail, headNext);
                } else {
                    // Queue is not empty
                    E item = headNext.item;

                    // Try to swing head forward
                    if (head.compareAndSet(currentHead, headNext)) {
                        return item; // Success!
                    }
                }
            }
        }
    }

    public boolean isEmpty() {
        return head.get() == tail.get();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Lock-Free Queue ===\n");

        LockFreeQueue<Integer> queue = new LockFreeQueue<>();

        // Producer threads
        Thread[] producers = new Thread[3];
        for (int i = 0; i < 3; i++) {
            final int producerId = i;
            producers[i] = new Thread(() -> {
                for (int j = 0; j < 10; j++) {
                    int value = producerId * 100 + j;
                    queue.enqueue(value);
                    System.out.println("Enqueued: " + value);
                    try { Thread.sleep(10); }
                    catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
            producers[i].start();
        }

        // Consumer threads
        Thread[] consumers = new Thread[2];
        for (int i = 0; i < 2; i++) {
            consumers[i] = new Thread(() -> {
                for (int j = 0; j < 15; j++) {
                    Integer value = queue.dequeue();
                    if (value != null) {
                        System.out.println("  Dequeued: " + value);
                    }
                    try { Thread.sleep(20); }
                    catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
            consumers[i].start();
        }

        // Wait for all
        for (Thread t : producers) t.join();
        for (Thread t : consumers) t.join();

        System.out.println("\n✅ Done!");
    }
}