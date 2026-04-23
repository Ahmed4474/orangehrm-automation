package com.orangehrm.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads runtime configuration from {@code src/main/resources/config.properties}.
 * Values are cached on first access; the file is read exactly once per JVM lifetime.
 */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPS   = new Properties();

    static {
        try (InputStream in =
                     ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new RuntimeException(
                        "[ConfigReader] '" + CONFIG_FILE + "' not found on the classpath.");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new RuntimeException("[ConfigReader] Failed to load '" + CONFIG_FILE + "'.", e);
        }
    }

    private ConfigReader() {}

    /** Returns the trimmed value for {@code key}; throws if absent or blank. */
    public static String get(String key) {
        String value = PROPS.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new RuntimeException("[ConfigReader] Missing property: '" + key + "'");
        }
        return value.trim();
    }

    /** Returns the value for {@code key} parsed as an integer. */
    public static int getInt(String key) {
        try {
            return Integer.parseInt(get(key));
        } catch (NumberFormatException e) {
            throw new RuntimeException(
                    "[ConfigReader] Property '" + key + "' is not a valid integer.", e);
        }
    }
}