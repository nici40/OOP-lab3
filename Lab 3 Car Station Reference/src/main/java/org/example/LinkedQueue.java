package org.example;

import java.util.NoSuchElementException;
import java.util.Objects;

public final class LinkedQueue<T> implements Queue<T> {
    private Node<T> first;
    private Node<T> last;
    private int size;

    @Override
    public void enqueue(T item) {
        Node<T> node = new Node<>(Objects.requireNonNull(item));
        if (last == null) {
            first = node;
        } else {
            last.next = node;
        }
        last = node;
        size++;
    }

    @Override
    public T dequeue() {
        if (first == null) {
            throw new NoSuchElementException("Queue is empty");
        }
        T item = first.item;
        first = first.next;
        if (first == null) {
            last = null;
        }
        size--;
        return item;
    }

    @Override
    public int size() {
        return size;
    }

    private static final class Node<T> {
        private final T item;
        private Node<T> next;

        private Node(T item) {
            this.item = item;
        }
    }
}
