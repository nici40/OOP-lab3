package org.example;

public record GasStation(Logger logger) implements Refuelable {
    @Override
    public boolean accepts(CarType type) {
        return type == CarType.GAS;
    }

    @Override
    public void refuel(Car car) {
        logger.info("Refueling gas car %", car.id());
    }
}
