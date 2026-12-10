package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Config {
    private final Path directory;
    private final Map<String, String> values;

    private Config(Path directory, Map<String, String> values) {
        this.directory = directory;
        this.values = Collections.unmodifiableMap(values);
    }

    public static Config load(Path file) throws IOException, ConfigException {
        Map<String, String> values = new LinkedHashMap<>();
        int lineNumber = 0;
        for (String raw : Files.readAllLines(file)) {
            lineNumber++;
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int equal = line.indexOf('=');
            if (equal < 0 || line.substring(0, equal).isBlank()) {
                throw new ConfigException("Expected key = value at line " + lineNumber);
            }
            String key = line.substring(0, equal).strip();
            if (values.putIfAbsent(key, line.substring(equal + 1).strip()) != null) {
                throw new ConfigException("Duplicate key: " + key);
            }
        }
        return new Config(file.toAbsolutePath().getParent(), values);
    }

    public String get(String key) {
        return values.get(key);
    }

    public String getOr(String key, String fallback) {
        return values.getOrDefault(key, fallback);
    }

    public Map<String, String> entries() {
        return values;
    }

    public Path resolve(String path) {
        return directory.resolve(path).normalize();
    }

    public int serveEvery() throws ConfigException {
        try {
            int interval = Integer.parseInt(getOr("serve.every", "5"));
            if (interval > 0) {
                return interval;
            }
        } catch (NumberFormatException ignored) {
            // Use the same diagnostic for invalid and nonpositive values.
        }
        throw new ConfigException("serve.every must be a positive integer");
    }
}
