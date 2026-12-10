package org.example;

public record PeopleDinner(Logger logger) implements Dineable {
    @Override
    public boolean accepts(Passengers passengers) {
        return passengers == Passengers.PEOPLE;
    }

    @Override
    public void serveDinner(Car car) {
        logger.info("Serving dinner to people in car %", car.id());
    }
}
