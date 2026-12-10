package org.example;

public final class NoStationException extends Exception {
    public NoStationException(Car car) {
        super("No station can take car " + car.id());
    }
}
