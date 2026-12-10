package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class JsonCarReader implements CarReader {
    private final Logger logger;

    public JsonCarReader(Logger logger) {
        this.logger = logger;
    }

    @Override
    public Result read(Path path) throws IOException {
        Object document;
        try {
            document = Json.parse(Files.readString(path));
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid JSON document: " + e.getMessage(), e);
        }
        if (document instanceof Map<?, ?> object) {
            document = object.get("cars");
        }
        if (!(document instanceof List<?> records)) {
            throw new IOException("Expected a JSON array of car records");
        }

        List<Car> cars = new ArrayList<>();
        int rejected = 0;
        for (int index = 0; index < records.size(); index++) {
            Object record = records.get(index);
            try {
                Car car = parse(record);
                cars.add(car);
                logger.trace("Read car % at JSON record %", car.id(), index + 1);
            } catch (InvalidCarException e) {
                rejected++;
                Object id = record instanceof Map<?, ?> car ? car.get("id") : null;
                logger.error("Rejected JSON record % (car %): %", index + 1, id, e.getMessage());
            }
        }
        return new Result(cars, rejected);
    }

    private Car parse(Object record) throws InvalidCarException {
        if (!(record instanceof Map<?, ?> fields)) {
            throw new InvalidCarException("expected an object");
        }
        String type = text(fields, "type");
        String passengers = text(fields, "passengers");
        if (!(fields.get("isDining") instanceof Boolean dining)) {
            throw new InvalidCarException("isDining must be a JSON boolean");
        }
        return CarInput.parse(CarInput.integerText(fields.get("id")), type, passengers,
                dining.toString(), CarInput.integerText(fields.get("consumption")));
    }

    private String text(Map<?, ?> fields, String key) throws InvalidCarException {
        if (fields.get(key) instanceof String value) {
            return value;
        }
        throw new InvalidCarException(key + " must be a string");
    }
}
