package org.example;

import java.util.List;

public final class Dispatcher {
    private final List<CarStation> stations;
    private final Logger logger;
    private final Statistics stats;

    public Dispatcher(List<CarStation> stations, Logger logger, Statistics stats) {
        this.stations = List.copyOf(stations);
        this.logger = logger;
        this.stats = stats;
    }

    public void dispatch(Car car) throws NoStationException {
        for (CarStation station : stations) {
            if (station.canServe(car)) {
                if (station.isFull()) {
                    logger.warn("Station % is full for car %, trying the next station", station.name(), car.id());
                } else {
                    station.addCar(car);
                    return;
                }
            }
        }
        throw new NoStationException(car);
    }

    public void finish() {
        for (CarStation station : stations) {
            station.serveCars(stats);
        }
    }
}
