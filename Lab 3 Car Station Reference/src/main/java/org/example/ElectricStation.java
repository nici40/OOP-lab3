package org.example;

public record ElectricStation(Logger logger) implements Refuelable {
    @Override
    public boolean accepts(CarType type) {
        return type == CarType.ELECTRIC;
    }

    @Override
    public void refuel(Car car) {
        logger.info("Refueling electric car %", car.id());
    }
}
