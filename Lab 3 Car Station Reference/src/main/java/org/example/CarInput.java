package org.example;

final class CarInput {
    private CarInput() {
    }

    static Car parse(String id, String type, String passengers, String dining, String consumption)
            throws InvalidCarException {
        try {
            int number = Integer.parseInt(id);
            CarType fuel;
            try {
                fuel = CarType.valueOf(type);
            } catch (IllegalArgumentException e) {
                throw new InvalidCarException("unknown type " + type);
            }
            Passengers group;
            try {
                group = Passengers.valueOf(passengers);
            } catch (IllegalArgumentException e) {
                throw new InvalidCarException("invalid passengers " + passengers);
            }
            if (!"true".equals(dining) && !"false".equals(dining)) {
                throw new InvalidCarException("isDining must be true or false");
            }
            int amount = Integer.parseInt(consumption);
            if (amount < 0) {
                throw new InvalidCarException("consumption must be nonnegative");
            }
            return new Car(number, fuel, group, Boolean.parseBoolean(dining), amount);
        } catch (NumberFormatException e) {
            throw new InvalidCarException("id and consumption must be integers (" + id + ", " + consumption + ")");
        }
    }

    static String integerText(Object value) {
        if (value instanceof Double number && number == Math.rint(number)
                && number >= Integer.MIN_VALUE && number <= Integer.MAX_VALUE) {
            return Integer.toString(number.intValue());
        }
        return "invalid integer";
    }
}
