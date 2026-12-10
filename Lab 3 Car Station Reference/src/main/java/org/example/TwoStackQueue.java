package org.example;

import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class TwoStackQueue<T> implements Queue<T> {
    private final ArrayList<T> incoming = new ArrayList<>();
    private final ArrayList<T> outgoing = new ArrayList<>();

    @Override
    public void enqueue(T item) {
        incoming.add(Objects.requireNonNull(item));
    }

    @Override
    public T dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue is empty");
        }
        if (outgoing.isEmpty()) {
            while (!incoming.isEmpty()) {
                outgoing.add(incoming.removeLast());
            }
        }
        return outgoing.removeLast();
    }

    @Override
    public int size() {
        return incoming.size() + outgoing.size();
    }
}
