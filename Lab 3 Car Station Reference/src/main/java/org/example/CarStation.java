package org.example;

public final class CarStation {
    private final String name;
    private final Queue<Car> queue;
    private final Refuelable fuel;
    private final Dineable dining;
    private final Logger logger;

    public CarStation(String name, Queue<Car> queue, Refuelable fuel, Dineable dining, Logger logger) {
        this.name = name;
        this.queue = queue;
        this.fuel = fuel;
        this.dining = dining;
        this.logger = logger;
    }

    public String name() {
        return name;
    }

    public boolean canServe(Car car) {
        return fuel.accepts(car.type()) && (!car.isDining() || dining.accepts(car.passengers()));
    }

    public boolean isFull() {
        return queue.isFull();
    }

    public void addCar(Car car) {
        queue.enqueue(car);
        logger.trace("Queued car % at %", car.id(), name);
    }

    public void serveCars(Statistics stats) {
        int count = queue.size();
        while (!queue.isEmpty()) {
            Car car = queue.dequeue();
            if (car.isDining()) {
                dining.serveDinner(car);
            }
            fuel.refuel(car);
            stats.recordServed(car);
        }
        if (count > 0) {
            logger.info("Station % served % cars", name, count);
        }
    }
}
