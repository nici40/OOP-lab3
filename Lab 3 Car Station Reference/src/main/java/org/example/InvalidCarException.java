package org.example;

public final class InvalidCarException extends Exception {
    public InvalidCarException(String reason) {
        super(reason);
    }
}
