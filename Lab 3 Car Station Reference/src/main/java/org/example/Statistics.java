package org.example;

import java.util.EnumMap;
import java.util.Map;

public final class Statistics {
    private final Map<CarType, Integer> fuelCounts = new EnumMap<>(CarType.class);
    private final Map<CarType, Long> consumption = new EnumMap<>(CarType.class);
    private final Map<Passengers, Integer> passengerCounts = new EnumMap<>(Passengers.class);
    private final Map<Passengers, Integer> diningBy = new EnumMap<>(Passengers.class);
    private final int rejected;
    private int served;
    private int unserved;
    private int dining;

    public Statistics(int rejected) {
        this.rejected = rejected;
    }

    public void recordServed(Car car) {
        served++;
        fuelCounts.merge(car.type(), 1, Integer::sum);
        consumption.merge(car.type(), (long) car.consumption(), Long::sum);
        passengerCounts.merge(car.passengers(), 1, Integer::sum);
        if (car.isDining()) {
            dining++;
            diningBy.merge(car.passengers(), 1, Integer::sum);
        }
    }

    public void recordUnserved() {
        unserved++;
    }

    public String toJson(Long seed) {
        return "{"
                + (seed == null ? "" : "\"SEED\":" + seed + ",")
                + "\"TOTAL\":" + (served + unserved + rejected)
                + ",\"REJECTED\":" + rejected
                + ",\"ELECTRIC\":" + fuelCounts.getOrDefault(CarType.ELECTRIC, 0)
                + ",\"GAS\":" + fuelCounts.getOrDefault(CarType.GAS, 0)
                + ",\"PEOPLE\":" + passengerCounts.getOrDefault(Passengers.PEOPLE, 0)
                + ",\"ROBOTS\":" + passengerCounts.getOrDefault(Passengers.ROBOTS, 0)
                + ",\"DINING\":" + dining
                + ",\"NOT_DINING\":" + (served - dining)
                + ",\"DINING_BY\":{\"PEOPLE\":" + diningBy.getOrDefault(Passengers.PEOPLE, 0)
                + ",\"ROBOTS\":" + diningBy.getOrDefault(Passengers.ROBOTS, 0) + "}"
                + ",\"CONSUMPTION\":{\"ELECTRIC\":" + consumption.getOrDefault(CarType.ELECTRIC, 0L)
                + ",\"GAS\":" + consumption.getOrDefault(CarType.GAS, 0L) + "}"
                + ",\"SERVED\":" + served + ",\"UNSERVED\":" + unserved + "}";
    }
}
