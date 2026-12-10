package org.example;

public final class NoDining implements Dineable {
    @Override
    public boolean accepts(Passengers passengers) {
        return false;
    }

    @Override
    public void serveDinner(Car car) {
        // This station has no restaurant.
    }
}
