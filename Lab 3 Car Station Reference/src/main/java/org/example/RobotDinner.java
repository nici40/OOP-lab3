package org.example;

public record RobotDinner(Logger logger) implements Dineable {
    @Override
    public boolean accepts(Passengers passengers) {
        return passengers == Passengers.ROBOTS;
    }

    @Override
    public void serveDinner(Car car) {
        logger.info("Serving dinner to robots in car %", car.id());
    }
}
