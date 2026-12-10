package org.example;

public interface Refuelable {
    boolean accepts(CarType type);
    void refuel(Car car);
}
