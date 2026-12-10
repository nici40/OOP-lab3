package org.example;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class JsonFormatter implements Formatter {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public String format(Logger.LogLevel level, String name, String message) {
        return "{\"time\":" + Json.quote(LocalTime.now().format(TIME))
                + ",\"level\":" + Json.quote(level.name())
                + ",\"logger\":" + Json.quote(String.valueOf(name))
                + ",\"message\":" + Json.quote(String.valueOf(message)) + "}";
    }
}
