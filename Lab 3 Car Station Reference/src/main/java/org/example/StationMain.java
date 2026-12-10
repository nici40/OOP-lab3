package org.example;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Locale;

public final class StationMain {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java org.example.StationMain <config-file>");
            System.exit(2);
        }
        try {
            run(Path.of(args[0]));
        } catch (NoSuchFileException e) {
            System.err.println("ERROR: File not found: " + e.getFile());
            System.exit(1);
        } catch (ConfigException | IOException | UncheckedIOException | IllegalArgumentException e) {
            System.err.println("ERROR: " + e.getMessage());
            System.exit(1);
        }
    }

    static void run(Path configFile) throws IOException, ConfigException {
        Config config = Config.load(configFile);
        int interval = config.serveEvery();
        Long seed = parseSeed(config);
        LoggerFactory loggers = new LoggerFactory(config);
        Logger logger = loggers.create("Dispatcher");
        loggers.logDefaults(logger);
        var stations = new StationFactory(loggers).load(config);
        Path input = config.resolve(config.getOr("input", "cars.txt"));
        CarReader.Result records = readerFor(input, loggers.create("CarReader")).read(input);

        Statistics stats = new Statistics(records.rejected());
        Dispatcher dispatcher = new Dispatcher(stations, logger, stats);
        int sinceService = 0;
        for (Car car : records.cars()) {
            try {
                dispatcher.dispatch(car);
            } catch (NoStationException e) {
                logger.error(e.getMessage());
                stats.recordUnserved();
            }
            if (++sinceService == interval) {
                dispatcher.finish();
                sinceService = 0;
            }
        }
        dispatcher.finish();
        String summary = stats.toJson(seed);
        logger.info("Final statistics: %", summary);
        System.out.println(summary);
    }

    private static CarReader readerFor(Path path, Logger logger) throws ConfigException {
        String file = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (file.endsWith(".txt")) {
            return new LinesCarReader(logger);
        }
        if (file.endsWith(".json")) {
            return new JsonCarReader(logger);
        }
        throw new ConfigException("Input file must end with .txt or .json");
    }

    private static Long parseSeed(Config config) throws ConfigException {
        String seed = config.get("input.seed");
        if (seed == null) {
            return null;
        }
        try {
            return Long.parseLong(seed);
        } catch (NumberFormatException e) {
            throw new ConfigException("input.seed must be an integer");
        }
    }
}
