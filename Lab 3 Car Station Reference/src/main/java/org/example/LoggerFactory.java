package org.example;

import java.util.ArrayList;
import java.util.List;

public final class LoggerFactory {
    private final Logger.LogLevel level;
    private final Formatter formatter;
    private final Sink sink;
    private final List<String> missingKeys = new ArrayList<>();

    public LoggerFactory(Config config) throws ConfigException {
        String levelName = read(config, "log.level", "INFO");
        try {
            level = Logger.LogLevel.valueOf(levelName);
        } catch (IllegalArgumentException e) {
            throw new ConfigException("Unknown log.level: " + levelName);
        }

        String format = read(config, "log.format", "pattern");
        formatter = switch (format) {
            case "pattern" -> new PatternFormatter(read(config, "log.pattern", PatternFormatter.DEFAULT_FORMAT));
            case "json", "structured" -> new JsonFormatter();
            default -> throw new ConfigException("Unknown log.format: " + format);
        };

        List<Sink> sinks = new ArrayList<>();
        for (String name : read(config, "log.sinks", "console").split(",", -1)) {
            sinks.add(switch (name.strip()) {
                case "console" -> defaultSink();
                case "file" -> {
                    String file = read(config, "log.file", "app.log");
                    if (file.isBlank()) {
                        throw new ConfigException("log.file must contain a path");
                    }
                    yield new FileSink(config.resolve(file));
                }
                default -> throw new ConfigException("Unknown log sink: " + name.strip());
            });
        }
        sink = sinks.size() == 1 ? sinks.getFirst() : new MultiSink(sinks);
    }

    private String read(Config config, String key, String fallback) {
        if (config.get(key) == null) {
            missingKeys.add(key);
        }
        return config.getOr(key, fallback);
    }

    public Logger create(String name) {
        return new Logger(name, formatter, sink, level);
    }

    public void logDefaults(Logger logger) {
        for (String key : missingKeys) {
            logger.warn("Missing %, using the default", key);
        }
    }

    static Formatter defaultFormatter() {
        return new PatternFormatter();
    }

    static Sink defaultSink() {
        return new ConsoleSink();
    }
}
