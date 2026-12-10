package org.example;

import java.util.NoSuchElementException;
import java.util.Objects;

public final class CircularQueue<T> implements Queue<T> {
    private final Object[] items;
    private int head;
    private int size;

    public CircularQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        items = new Object[capacity];
    }

    @Override
    public void enqueue(T item) {
        if (isFull()) {
            throw new QueueFullException("Circular queue capacity is " + items.length);
        }
        items[(head + size) % items.length] = Objects.requireNonNull(item);
        size++;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue is empty");
        }
        T item = (T) items[head];
        items[head] = null;
        head = (head + 1) % items.length;
        size--;
        return item;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isFull() {
        return size == items.length;
    }
}
