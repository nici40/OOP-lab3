package org.example;

public final class QueueFullException extends IllegalStateException {
    public QueueFullException(String message) {
        super(message);
    }
}
