package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads key-value pairs from src/test/resources/config.properties.
 * Use ConfigManager.get("key") anywhere in the framework.
 */
public class ConfigManager {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream is = ConfigManager.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (is == null) {
                throw new RuntimeException("config.properties not found on classpath");
            }
            PROPERTIES.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static String get(String key) {
        return PROPERTIES.getProperty(key);
    }

    public static String getBaseUri() {
        return get("base.uri");
    }
}
