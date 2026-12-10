package org.example;

import java.util.ArrayList;
import java.util.List;

public final class StationFactory {
    private final LoggerFactory loggers;
    private final Logger logger;

    public StationFactory(LoggerFactory loggers) {
        this.loggers = loggers;
        logger = loggers.create("StationFactory");
    }

    public List<CarStation> load(Config config) throws ConfigException {
        List<CarStation> stations = new ArrayList<>();
        for (var entry : config.entries().entrySet()) {
            if (!entry.getKey().startsWith("station.")) {
                continue;
            }
            String name = entry.getKey().substring("station.".length());
            try {
                stations.add(create(name, entry.getValue()));
            } catch (ConfigException e) {
                logger.error("Station % skipped: %", name, e.getMessage());
            }
        }
        if (stations.isEmpty()) {
            throw new ConfigException("No valid stations are configured");
        }
        return stations;
    }

    public CarStation create(String name, String spec) throws ConfigException {
        String[] fields = spec.split("\\s+");
        if (name.isBlank() || fields.length < 3 || fields.length > 4) {
            throw new ConfigException("Expected a name, fuel, restaurant, queue, and optional capacity");
        }
        Logger stationLog = loggers.create(name);
        Refuelable fuel = switch (fields[0]) {
            case "GAS" -> new GasStation(stationLog);
            case "ELECTRIC" -> new ElectricStation(stationLog);
            default -> throw new ConfigException("Unknown fuel: " + fields[0]);
        };
        Dineable dining = switch (fields[1]) {
            case "PEOPLE" -> new PeopleDinner(stationLog);
            case "ROBOTS" -> new RobotDinner(stationLog);
            case "NONE" -> new NoDining();
            default -> throw new ConfigException("Unknown restaurant: " + fields[1]);
        };
        Queue<Car> queue = switch (fields[2]) {
            case "circular" -> new CircularQueue<>(capacity(fields));
            case "linked" -> new LinkedQueue<>();
            case "two-stacks" -> new TwoStackQueue<>();
            default -> throw new ConfigException("Unknown queue: " + fields[2]);
        };
        logger.info("Built station % (fuel %, restaurant %, queue %)", name, fields[0], fields[1], fields[2]);
        return new CarStation(name, queue, fuel, dining, stationLog);
    }

    private int capacity(String[] fields) throws ConfigException {
        if (fields.length == 4) {
            try {
                int capacity = Integer.parseInt(fields[3]);
                if (capacity > 0) {
                    return capacity;
                }
            } catch (NumberFormatException ignored) {
                // Report the same error as a missing or nonpositive capacity.
            }
        }
        throw new ConfigException("A circular queue needs a positive integer capacity");
    }
}
